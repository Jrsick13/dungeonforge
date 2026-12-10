package dungeonforge.core;

import dungeonforge.behavior.CombatStrategy;
import dungeonforge.states.IdleState;
import dungeonforge.states.MonsterState;

public class Monster extends Entity {

    private final String species;
    private final int xpReward;
    private CombatStrategy strategy;
    private MonsterState state = new IdleState();

    public Monster(String species, int maxHp, int attackPower, int xpReward) {
        super(species, maxHp, attackPower, 0);
        this.species = species;
        this.xpReward = xpReward;
    }

    public String getSpecies() { return species; }
    public int getXpReward()   { return xpReward; }

    public CombatStrategy getStrategy()              { return strategy; }
    public void setStrategy(CombatStrategy strategy) { this.strategy = strategy; }

    public MonsterState getState() { return state; }

    public void setState(MonsterState nextState) {
        if (nextState == null || nextState == this.state) {
            return;
        }
        this.state = nextState;
        this.state.onEnter(this);
    }

    public double hpFraction() { return maxHp == 0 ? 0 : (double) hp / maxHp; }

    @Override
    public String describe() {
        return species + " (" + hp + "/" + maxHp + " HP, ATK " + attackPower
                + ", " + state.label() + ")";
    }
}