package dungeonforge.factory;

import dungeonforge.items.Armor;
import dungeonforge.items.Item;
import dungeonforge.items.Weapon;

public class CryptThemeKit implements ThemeKit {
    private final MonsterFactory monsterFactory;

    public CryptThemeKit(MonsterFactory monsterFactory) {
        this.monsterFactory = monsterFactory;
    }

    @Override
    public String themeName() {
        return "Crypt";
    }

    @Override
    public MonsterDef createMonster(int depth) {
        return new MonsterDef("crypt_minion", "Crypt Ghoul", 20, 5, 10, "Crypt", false);
    }

    @Override
    public MonsterDef createBoss(int depth) {
        return new MonsterDef("crypt_boss", "Bone Tyrant", 50, 12, 30, "Crypt", true);
    }

    @Override
    public Item createLoot(int depth) {
        if (depth >= 2) {
            return new Armor("Grave Shroud", 3.0, 43, 3);
        }
        return new Weapon("Bone Shortsword", 2.0, 50, 6);
    }
    @Override
    public String createRoomFlavor() {
        return "The air is cold and smells of ancient dust and decay.";
    }

    @Override
    public MonsterFactory getMonsterFactory() {
        return monsterFactory;
    }
}