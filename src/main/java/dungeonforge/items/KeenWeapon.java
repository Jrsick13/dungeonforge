package dungeonforge.items;

public class KeenWeapon extends WeaponDecorator {
    public KeenWeapon(Weapon wrapped) {
        super(wrapped);
    }

    @Override
    protected String prefix() {
        return "Keen";
    }

    @Override
    protected int valueBonus() {
        return 50;
    }

    @Override
    public int getDamage() {
        return (int) Math.round(wrapped.getDamage() * 1.5);
    }
}