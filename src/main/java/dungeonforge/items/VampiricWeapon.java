package dungeonforge.items;

public class VampiricWeapon extends WeaponDecorator {
    public VampiricWeapon(Weapon wrapped) {
        super(wrapped);
    }

    @Override
    protected String prefix() {
        return "Vampiric";
    }

    @Override
    protected int valueBonus() {
        return 90;
    }

    @Override
    public int lifesteal() {
        return Math.max(1, wrapped.getDamage() / 4);
    }
}