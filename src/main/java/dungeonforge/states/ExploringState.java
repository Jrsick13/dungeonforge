package dungeonforge.states;

import java.util.List;

public class ExploringState implements GameState {

    @Override
    public List<String> availableCommands() {
        return List.of(
                "north", "south", "down",
                "take", "drop", "use", "loot", "undo", "pack",
                "look", "inventory", "status", "quests", "history", "help", "quit"
        );
    }

    @Override
    public String name() {
        return "Exploring";
    }
}