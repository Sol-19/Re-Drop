package abilities.debuffs;

public class Shutdown extends Debuff {
    // Used by Monster.takeDamage
    public static final double HP_THRESHOLD = 0.10;

    public Shutdown() {
        super("Dies when its HP drops below 10%");
    }
}
