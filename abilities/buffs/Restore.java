package abilities.buffs;

public class Restore extends Buff {
    // Used by Monster.takeDamage
    public static final double HP_THRESHOLD = 0.30;

    public Restore() {
        super("Once, recovers full HP when its HP drops below 30%");
    }
}
