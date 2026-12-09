package dungeonforge.events;

import dungeonforge.core.Player;

public class DamageMeter implements GameEventListener {

    private final EventBus bus;
    private final Player player;
    private final double threshold;

    public DamageMeter(EventBus bus, Player player, double threshold) {
        this.bus = bus;
        this.player = player;
        this.threshold = threshold;
    }

    @Override
    public void onEvent(GameEvent event) {

    }
}
