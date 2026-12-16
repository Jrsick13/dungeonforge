package dungeonforge.items; // match your existing package

public interface Weapon extends Item {
    int getDamage();

    default int lifesteal() {
        return 0;
    }
}