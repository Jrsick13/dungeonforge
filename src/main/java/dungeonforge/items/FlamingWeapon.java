package dungeonforge.items;

public class FlamingWeapon extends WeaponDecorator {
    public FlamingWeapon(Weapon wrapped) {
        super(wrapped);
    }

    @Override
    protected String prefix() {
        return "Flaming";
    }

    @Override
    protected int valueBonus() {
        return 60;
    }

    @Override
    public int getDamage() {
        return wrapped.getDamage() + 4;
    }
}