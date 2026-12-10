# Week 8 Evidence

## 1. BEFORE — the two problems

### Problem A: mode checks scattered across commands

```bash
grep -rn "hasLivingMonsters" src/main/java/dungeonforge/commands/
```

**Paste it. How many command classes re-implement the same check?**

```
src\main\java\dungeonforge\commands\CommandParser.java:172:        if 
(room.hasLivingMonsters()) {
src\main\java\dungeonforge\commands\DropCommand.java:21:        if 
(room().hasLivingMonsters()) {
src\main\java\dungeonforge\commands\MoveCommand.java:19:        if 
(room().hasLivingMonsters()) {
src\main\java\dungeonforge\commands\TakeCommand.java:13:        if 
(room().hasLivingMonsters()) {
```

**Play a turn: start a fight, then type `north`. Paste what happens:**

```
[HP 78/80] > hit

  You hit Ghoul for 10.

[HP 78/80] > north

  You cannot walk away with enemies still standing.
```

**Now type `help` during that fight. Does it list `north`?** Yes
**Should it?**


### Problem B: the monster lifecycle as a string plus conditionals

```bash
grep -n "getStateName" src/main/java/dungeonforge/core/Combat.java
```

**Paste it. Which three methods branch on the state name?**

```
src\main\java\dungeonforge\core\Combat.java:65:        String current = 
m.getStateName();
src\main\java\dungeonforge\core\Combat.java:109:        String state = 
m.getStateName();
src\main\java\dungeonforge\core\Combat.java:147:        if 
(m.getStateName().equals("enraged")) {
```

**Answer before you refactor:**

1. To add a "stunned" state, which methods must you edit?
   2 methods (updateMonsterState and monsterActs); or 3 if something also triggers the stun (plus tracking how long it lasts).
2. Reading `updateMonsterState()`, which states can follow `enraged`? How long did it take you
   to be sure?
   Only fleeing (plus dead if !m.isAlive() at the top). It takes a little reading through the if branches to be sure.
3. What stops `setStateName("dancing")` from compiling?
   Nothing. Since setStateName takes any String, "dancing" compiles fine and can silently break behavior.

## 2. AFTER — US-6.1 and US-6.2

**Paste `help` in Exploring and in Combat, side by side:**

```
--- Exploring Mode ---
Available commands: north, south, down, take, drop, use, loot, undo, pack, look, inventory, status, quests, history, help, quit

--- Combat Mode ---
Available commands: attack, use, flee, undo, look, inventory, status, quests, history, help, quit
```

**Paste an attempt to move during combat:**

```
> north
You cannot 'north' in Combat. Available: attack, use, look, inventory, status, quests, history, help, quit
```

**Paste the grep proving the guards are gone:**

```bash
grep -rn "hasLivingMonsters" src/main/java/dungeonforge/commands/
```

```
src\main\java\dungeonforge\commands\CommandParser.java:190:        if 
(room.hasLivingMonsters()) {
src\main\java\dungeonforge\commands\GameContext.java:67:        if (currentRoom != 
null && currentRoom.hasLivingMonsters()) {
```

**Paste entering and leaving the pack, and the prompt in each mode:**

```
[Exploring | HP 80/80] > pack

  You open your pack.

[Inventory | HP 80/80] > back

  You close your pack.

[Exploring | HP 80/80] > north

```

## 3. AFTER — US-6.3

**Paste the grep proving `Combat` no longer knows any state name:**

```bash
grep -n "getStateName\|\"enraged\"\|\"idle\"" src/main/java/dungeonforge/core/Combat.java
```

```
Nothing
```

**Paste a fight showing a monster moving through its lifecycle:**

```
[Exploring | HP 80/80] > north

  You go north.
  ACHIEVEMENT: Cornered -- Force an enemy to change tactics
  Ghoul changes tactics: idle -> hunting.

[Combat | HP 80/80] > attack

  You hit Ghoul for 10.
  Ghoul hits you for 2.
  Ghoul changes tactics: hunting -> enraged.
  Ghoul hits you for 3.

[Combat | HP 75/80] > attack

  You hit Ghoul for 10.
  Ghoul changes tactics: enraged -> dead.
  ACHIEVEMENT: First Blood -- Defeat your first monster
  Ghoul dies. +12 XP
```

## 4. AFTER — US-6.4

**Paste the test output (or a demo) showing a healer that becomes aggressive when enraged:**

```
Tests run: 17, Failures: 0, Errors: 0, Skipped: 0
```

**In one sentence: which one changed the other, and could it have gone the other way?**
Entering EnragedState changed the monster's strategy to AggressiveStrategy (and entering FleeingState changed it to SkittishStrategy), whereas setting a strategy directly never changes the monster's state, so the relationship only goes one way from state to strategy.

## 5. Tests and CI

**`mvn test` summary:**

```
Tests run: 70, Failures: 0, Errors: 0, Skipped: 0
```

**Green CI URL:**

## 6. Sprint review — one sentence

> What can the project do now that it could not do last week?
DungeonForge can now gate commands by game mode (ExploringState, CombatState, InventoryState, GameOverState), let monsters transition through states and update their combat strategies on state entry without hardcoding state names in Combat, and undo full combat turns including monster counter-attacks and kill rewards.
