package dungeonforge.states;

import java.util.List;

public class InventoryState implements GameState {

    @Override
    public List<String> availableCommands() {
        return List.of(
                "inventory", "use", "drop", "back",
                "look", "status", "quests", "history", "help", "quit"
        );
    }

    @Override
    public String name() {
        return "Inventory";
    }
}