package dungeonforge.states;

import java.util.List;

public class GameOverState implements GameState {

    @Override
    public List<String> availableCommands() {
        return List.of("status", "history", "help", "quit");
    }

    @Override
    public String name() {
        return "GameOver";
    }
}