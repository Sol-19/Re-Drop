package abilities.buffs;

public class Revive extends Buff {
    // Used by Monster.takeDamage: a 50% chance to come back with 25% of max HP
    public static final double CHANCE = 0.5;
    public static final double HP_PERCENT = 0.25;

    public Revive() {
        super("May revive once with a little HP");
    }
}
