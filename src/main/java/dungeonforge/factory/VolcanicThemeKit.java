package dungeonforge.factory;

import dungeonforge.core.Monster;
import dungeonforge.items.Item;

public class VolcanicThemeKit implements ThemeKit {
    private final MonsterFactory monsterFactory;

    public VolcanicThemeKit(MonsterFactory monsterFactory) {
        this.monsterFactory = monsterFactory;
    }

    @Override
    public String themeName() {
        return "Volcanic";
    }

    @Override
    public Monster createMonster(int depth) {
        MonsterDef def = new MonsterDef("volcanic_minion", "Magma Crawler", 30, 8, 18, "Volcanic", false, "aggressive");
        monsterFactory.register(def);
        return monsterFactory.create(def.getId(), depth);
    }

    @Override
    public Monster createBoss(int depth) {
        MonsterDef def = new MonsterDef("volcanic_boss", "Magma Tyrant", 70, 16, 45, "Volcanic", true, "aggressive");
        monsterFactory.register(def);
        return monsterFactory.create(def.getId(), depth);
    }

    @Override
    public Item createLoot(int depth) {
        return null;
    }

    @Override
    public String createRoomFlavor() {
        return "The ground trembles with the heartbeat of an underground inferno.";
    }
}