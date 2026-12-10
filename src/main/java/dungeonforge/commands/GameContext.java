package dungeonforge.commands;

import dungeonforge.core.Combat;
import dungeonforge.core.GameWorld;
import dungeonforge.core.Player;
import dungeonforge.core.Room;
import dungeonforge.events.EventBus;
import dungeonforge.states.CombatState;
import dungeonforge.states.ExploringState;
import dungeonforge.states.GameOverState;
import dungeonforge.states.GameState;
import dungeonforge.states.InventoryState;

import java.util.List;

public class GameContext {

    private final GameWorld world;
    private final Player player;
    private final EventBus bus;
    private final Combat combat;
    private final CommandHistory history;

    private Room currentRoom;
    private GameState state = new ExploringState();

    public GameContext(GameWorld world, Player player, EventBus bus,
                       Combat combat, CommandHistory history) {
        this.world = world;
        this.player = player;
        this.bus = bus;
        this.combat = combat;
        this.history = history;
        this.currentRoom = world.startingRoom();
    }

    public GameWorld getWorld()          { return world; }
    public Player getPlayer()            { return player; }
    public EventBus getBus()             { return bus; }
    public Combat getCombat()            { return combat; }
    public CommandHistory getHistory()   { return history; }
    public Room getCurrentRoom()         { return currentRoom; }
    public void setCurrentRoom(Room r)   { this.currentRoom = r; }

    public GameState getState()          { return state; }

    public void transitionTo(GameState next) {
        if (next == null || next == this.state) return;
        this.state.onExit(this);
        this.state = next;
        this.state.onEnter(this);
    }

    public List<String> allowedVerbs() {
        return state.availableCommands();
    }

    /** World's condition picks the mode; leaves InventoryState alone. */
    public void syncState() {
        if (!player.isAlive() || state instanceof GameOverState) {
            transitionTo(new GameOverState());
            return;
        }
        if (state instanceof InventoryState) {
            return;
        }
        if (currentRoom != null && currentRoom.hasLivingMonsters()) {
            if (!(state instanceof CombatState)) {
                transitionTo(new CombatState());
            }
        } else if (!(state instanceof ExploringState)) {
            transitionTo(new ExploringState());
        }
    }

    public boolean isRunning() {
        return !(state instanceof GameOverState) && player.isAlive();
    }

    public void stop() {
        transitionTo(new GameOverState());
    }

    /** After a turn-ending command, the monsters get their round. */
    public void runMonsterTurns() {
        if (player.isAlive()) combat.monsterTurns(player, currentRoom);
    }
}