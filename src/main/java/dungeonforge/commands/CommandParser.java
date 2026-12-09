package dungeonforge.commands;

import dungeonforge.core.DungeonLevel;
import dungeonforge.core.Monster;
import dungeonforge.core.Room;
import dungeonforge.events.AchievementSystem;
import dungeonforge.events.Quest;
import dungeonforge.events.QuestTracker;
import dungeonforge.items.Item;

import java.util.*;

public class CommandParser {
    private final Map<String, CommandFactory> registry = new LinkedHashMap<>();
    private final Map<String, String> aliases = new LinkedHashMap<>();

    private final QuestTracker quests;
    private final AchievementSystem achievements;

    public CommandParser(QuestTracker quests, AchievementSystem achievements) {
        this.quests = quests;
        this.achievements = achievements;

        registerDefaults();
    }

    public void register(String verb, CommandFactory factory) { registry.put(verb, factory); }
    public void alias(String shortForm, String verb) { aliases.put(shortForm, verb); }
    public List<String> verbs() {return new ArrayList<>(registry.keySet()); }

    public Command parse(String input, GameContext ctx) {
        if(input == null || input.isBlank()) return new NoCommand(ctx.getBus(), "");

        String trimmed = input .trim();
        int space = trimmed.indexOf(' ');
        String verb = (space < 0) ? trimmed : trimmed.substring(0, space).toLowerCase();
        String args = (space < 0) ? "" : trimmed.substring(space + 1).trim();

        verb = aliases.getOrDefault(verb, verb);

        CommandFactory factory = registry.get(verb);
        if (factory == null) {
            return new NoCommand(ctx.getBus(), "You cannot '" + verb + "' here. 'help' for what you can do.");
        }
        return factory.create(ctx, args);
    }

    private void registerDefaults() {
        register("north", (GameContext c, String a) -> new MoveCommand(c, "north"));
        register("south", (GameContext c, String a) -> new MoveCommand(c, "south"));
        register("down", (GameContext c, String a) -> new MoveCommand(c, "down"));
        alias("n", "north");
        alias("s", "south");
        alias("d", "down");

        register("attack", AttackCommand::new);
        alias("a", "attack");
        alias("kill", "attack");
        alias("hit", "attack");

        register("take", TakeCommand::new);
        alias("get", "take");
        alias("t", "take");

        register("loot", (GameContext c, String a) -> {
            if (c.getCurrentRoom().hasLivingMonsters()) {
                return new NoCommand(c.getBus(), "Not while something is still moving in here.");
            }

            List<Command> steps = new ArrayList<>();
            for (Item floorItem : new ArrayList<>(c.getCurrentRoom().getFloorItems())) {
                if (floorItem != null) {
                    steps.add(new TakeCommand(c, floorItem.getName()));
                }
            }
            if (c.getCurrentRoom().getChest() != null) {
                for (Item chestItem : new ArrayList<>(c.getCurrentRoom().getChest().getContents())) {
                    if (chestItem != null) {
                        steps.add(new TakeCommand(c, chestItem.getName()));
                    }
                }
            }

            if (steps.isEmpty()) {
                return new NoCommand(c.getBus(), "There is nothing here to loot.");
            }
            return new MacroCommand("loot", steps);
        });

        register("drop", DropCommand::new);

        register("use", UseItemCommand::new);
        alias("drink", "use");
        alias("quaff", "use");

        register("look", (GameContext c, String a) -> new SimpleCommand("look",
                () -> c.getBus().message(describeRoom(c))));

        register("inventory", (GameContext c, String a) -> new SimpleCommand("inventory",
                () -> {
                    if (c.getPlayer().getInventory().isEmpty()) {
                        c.getBus().message("You are carrying nothing");
                        return;
                    }
                    StringBuilder b = new StringBuilder("You are carrying");
                    for (Item i : c.getPlayer().getInventory()) b.append("\n     - ").append(i.describe());
                    c.getBus().message(b.toString());
                }));

        register("status", (GameContext c, String a) -> new SimpleCommand("status",
                () -> c.getBus().message(c.getPlayer().describe())));

        register("quests", (GameContext c, String a) -> new SimpleCommand("quests", () -> {
            StringBuilder b = new StringBuilder("Quests:");
            for (Quest q : quests.getQuests()) b.append("\n       - ").append(q);
            b.append("\nAchievements: ").append(
                    achievements.getUnlocked().isEmpty() ? "(none yet)" :
                            String.join(", ", achievements.getUnlocked()));
            c.getBus().message(b.toString());
        }));

        register("help", (GameContext c, String a) -> new SimpleCommand("help", () -> {
            c.getBus().message("Available: " + verbs() + "\n Aliases: " + aliases);
            c.stop();
        }));
        alias("?", "help");

        register("quit", (GameContext c, String a) -> new SimpleCommand("quit", () -> {
            c.getBus().message("You lay down your pack");
            c.stop();
        }));
        alias("exit", "quit");

        register("undo", (GameContext c, String a) -> new SimpleCommand("undo", () -> {
            if (c.getHistory().undoLast()) {
                c.getBus().message("Undid last action.");
            } else {
                c.getBus().message("Nothing to undo.");
            }
        }));
        alias("u", "undo");

        register("history", (GameContext c, String a) -> new SimpleCommand("history", () -> {
            List<Command> log = c.getHistory().getReplayLog();
            if (log.isEmpty()) {
                c.getBus().message("No commands recorded yet.");
                return;
            }
            StringBuilder b = new StringBuilder("Command History:");
            for (int i = 0; i < log.size(); i++) {
                b.append("\n  ").append(i + 1).append(". ").append(log.get(i).getDescription());
            }
            c.getBus().message(b.toString());
        }));

    }

    public String describeRoom(GameContext c) {

        Room room = c.getCurrentRoom();
        DungeonLevel level = c.getWorld().levelContaining(room);
        StringBuilder b = new StringBuilder();
        b.append("["); b.append(room.getId()); b.append("Level "); b.append(level.getDepth()).append(": ")
                .append(level.getThemeKit());
        if (room.getFlavor().isEmpty()) b.append("\n   \"").append(room.getFlavor()).append("\"");
        if (room.hasLivingMonsters()) {
            b.append("\n Hostiles:");
            for (Monster m : room.getMonsters()) {
                if (m.isAlive()) b.append(" ").append(m.describe());
            }
        }
        for (Item i : room.getFloorItems()) {
            if (i != null) {
                b.append("\n  On the floor: ").append(i.describe());
            }
        }

        if (room.getChest() != null && !room.getChest().getContents().isEmpty()) {
            b.append("\n    ").append(room.getChest().getName()).append(": ");
            for (Item i : room.getChest().getContents()) {
                if (i != null) {
                    b.append("\n        ").append(i.describe());
                }
            }
        }
        b.append("\n   Exist: ").append(String.join(", ", room.getExits().keySet()));
        return b.toString();
    }
}