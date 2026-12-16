# Week 9 Evidence

Fill this in as you go. Parts 0–2 and Part 5 are graded on the *measurement*, not on the code.

---

## 0. The Sprint 6 carry-over (US-6.7)

Before any Decorator work. `docs/sprint-07-plan.md` has the story.

```bash
grep -n 'isRunning\|!running' src/main/java/dungeonforge/Main.java \
                              src/main/java/dungeonforge/commands/GameContext.java
```
src\main\java\dungeonforge\Main.java:111:        while (ctx.isRunning() &&
ctx.getPlayer().isAlive()) {
src\main\java\dungeonforge\Main.java:139:            if (!ctx.isRunning() ||
!ctx.getPlayer().isAlive()) break;
src\main\java\dungeonforge\commands\GameContext.java:52:        if
(!player.isAlive() || !running) {
src\main\java\dungeonforge\commands\GameContext.java:71:    public boolean
isRunning()           { return running; }
**Paste the output. How many places spell out the game-over rule?** ______

**Now open `GameOverState.java`. It lists four verbs. Try to reach one in play. What happens,
and why?**
[Combat | HP 80/80] > quit

You lay down your pack.
The room falls quiet.
=== YOU leave the dungeon behind === 'quests' for your record, or 'quit'.

**One sentence: `running` and `GameOverState` both mean "the game is over". Do they? Say what
each one actually means.**

running controls whether the input/game loop keeps advancing, whereas GameOverState represents a terminal game mode (isTerminal() == true) that locks state transitions and restricts allowed verbs.
---

## 1. BEFORE — count the problem

```bash
ls src/main/java/dungeonforge/items/ | grep -E 'Weapon|Enchant'
grep -rln "damage + 4" src/main/java/dungeonforge/items/
grep -rho "instanceof" src/main/java/dungeonforge/items/*.java | wc -l
grep -c "return null" src/main/java/dungeonforge/items/EnchantmentForge.java
wc -l src/main/java/dungeonforge/items/EnchantmentForge.java
```

| | Count |
|---|-------|
| Weapon/enchantment classes | 9     |
| Files containing the fire damage bonus | 4     |
| `instanceof` tests in `items/` | 34    |
| `return null` paths in `EnchantmentForge` | 13    |
| Lines in `EnchantmentForge` | 108   |

**Open `FlamingFrostVampiricWeapon.java`. Which of its methods contain arithmetic that also
appears, word for word, in another file?**
getDamage()  { return damage + 4 + 3; }

**You want a fourth enchantment, `keen`. Before you look anything up: how many new classes
would this package need?** ___15___

*(Write it down before reading on.)* For N enchantments the package needs 2^N − 1 classes.
N = 3 is 7. N = 4 is 15. N = 5 is 31.

---

## 2. BEFORE — reproduce all four defects

You start carrying a **Notched Shortsword**, so this works on turn one. Run
`mvn -q exec:java` and type exactly this:

```
equip shortsword
status
enchant shortsword with flaming
status
inventory
equip shortsword
status
enchant shortsword with flaming
enchant shortsword with keen
quit
```

**(a) Paste the two `status` lines from before and after the first `enchant`:**

```
[Exploring | HP 80/80] > status

  Delver  HP 80/80  ATK 15  DEF 3  Gold 0  XP 0  Carry 60.0kg  wielding Notched Shortsword [dmg 5] (2.5kg, 25g)
  Delver  HP 80/80  ATK 15  DEF 3  Gold 0  XP 0  Carry 60.0kg  wielding Notched Shortsword [dmg 5] (2.5kg, 25g)
```

**Did your damage change? Explain in one sentence why not.**
No, because equip or enchant only updates/wraps an item in inventory while status reads Player's own attack stat rather than computing damage from an equipped weapon.

**(b) Paste the refusal from the second `enchant ... with flaming`:**

```
[Exploring | HP 80/80] > enchant shortsword with flaming

  That weapon cannot take another flaming enchantment.
```

**Is there anything wrong with what you asked for? Yes or no — then say what the refusal was
really reporting.**
No, asking to apply a second flaming enchantment to a weapon is a completely valid gameplay request

**(c) Paste the response to `enchant ... with keen`:**

```
[Exploring | HP 80/80] > enchant shortsword with keen

  No such enchantment: keen
```

**(d) Open `EnchantmentForge.baseDamage()`. In one sentence: why does this method exist at all?
What would have to be true for it to be unnecessary?**
It exists to recover/infer the un-enchanted base damage from an already-wrapped/combined weapon object so EnchantmentForge can construct a new concrete combination class, which would be unnecessary if enchantments were composable decorators or separated from base item stats rather than baked into rigid combination classes.

**(e) Classify all four.** Two of these are the *design*; one is an ordinary *bug* that would
exist in any design. Which is which, and how do you know?

| Defect | Design, or ordinary bug? | How you can tell                                                                                                                                                                                                    |
|---|------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| (a) stale hand | Bug  | Equipping/enchanting doesn't update the displayed attack/weapon state used by status, which is a wiring/state-update bug rather than combinatorial class explosion.                                                 |
| (b) no double enchantment | Design | Enchantments are modeled as fixed subclasses/combinations rather than composable wrappers/decorators, so stacking the same enchantment again has no structural representation without another dedicated class/rule. |
| (c) no fourth enchantment | Design | Adding a new enchantment under subclassing requires an exponential explosion of combination classes, proving the static class hierarchy itself cannot scale cleanly.                                                |
| (d) base-value recovery | Design |Because enchantment modifiers are baked directly into concrete combination classes/methods instead of wrapping a base Item and delegating, the forge has to reverse-engineer or reconstruct base stats/values from wrapped objects.                                                                                                                                                                                                                     |

---

## 3. AFTER — US-7.3, the receipt

**Paste `git diff --stat HEAD~1` for the commit that added the fourth enchantment:**

```
[week-9-decorator 2298864] Implement US-7.3: add KeenWeapon decorator and register keen
 12 files changed, 123 insertions(+), 262 deletions(-)
 create mode 100644 src/main/java/dungeonforge/items/BasicWeapon.java
 delete mode 100644 src/main/java/dungeonforge/items/EnchantmentForge.java
 create mode 100644 src/main/java/dungeonforge/items/EnchantmentRegistry.java
 delete mode 100644 src/main/java/dungeonforge/items/FlamingFrostVampiricWeapon.java
 delete mode 100644 src/main/java/dungeonforge/items/FlamingFrostWeapon.java
 delete mode 100644 src/main/java/dungeonforge/items/FlamingVampiricWeapon.java
 delete mode 100644 src/main/java/dungeonforge/items/FrostVampiricWeapon.java
 create mode 100644 src/main/java/dungeonforge/items/KeenWeapon.java
 create mode 100644 src/main/java/dungeonforge/items/WeaponDecorator.java
 create mode 100644 src/test/java/dungeonforge/DecoratorTest.java
```

**New files:** ______  **Modified files:** ______  **Lines added to modified files:** ______

**Now re-run the Part 1 counts on the finished package:**

| | Before | After |
|---|---|---|
| Weapon/enchantment classes | | |
| Files containing the fire bonus | | |
| `instanceof` in `items/` | | |
| `return null` paths in the selection class | | |
| Lines in the selection class | | |

---

## 4. AFTER — US-7.4, order

**Paste your two order tests, and their four numbers:**

```java

```

| Stack | Result |
|---|---|
| `Flaming(Keen(sword))` | dmg ______ |
| `Keen(Flaming(sword))` | dmg ______ |
| `Vampiric(Flaming(sword))` | drain ______ |
| `Flaming(Vampiric(sword))` | drain ______ |

**One paragraph. Why is this correct behaviour rather than a bug?** *(There is one idea to
state, and everything else follows from it.)*


---

## 5. The payoff — what did NOT change

```bash
git diff --stat main -- src/main/java/dungeonforge/core/
```

**Which files in `core/` changed during this entire sprint?** ______

**`Combat.playerStrikes()` computes the damage the player deals and the hit points they drink
back. You added four enchantments this week, two of which change damage and one of which
changes healing. How many lines of `Combat.java` did you edit?** ______

**Explain that number** in two or three sentences, using the phrase *programs to the
interface* and naming which interface.


---

## 6. The honest accounting

**Of the four defects in Part 2, which one did Decorator fix, and which one did you fix?**


**Quote the lines that fixed the one Decorator did not.**

```java

```

**Would those lines have worked before the refactor?** ______

---

## 7. Retro line

**One sentence on something Decorator gave you, and one on something it did not.**
