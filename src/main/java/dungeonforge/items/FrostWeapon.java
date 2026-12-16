package dungeonforge.items;

public class FrostWeapon extends WeaponDecorator {
    public FrostWeapon(Weapon wrapped) {
        super(wrapped);
    }

    @Override
    protected String prefix() {
        return "Frost";
    }

    @Override
    protected int valueBonus() {
        return 45;
    }

    @Override
    public int getDamage() {
        return wrapped.getDamage() + 3;
    }
}