package dungeonforge.states;

import java.util.List;

public class CombatState implements GameState {

    @Override
    public List<String> availableCommands() {
        return List.of(
                "attack", "use",
                "look", "inventory", "status", "quests", "history", "help", "quit"
        );
    }

    @Override
    public String name() {
        return "Combat";
    }
}