package abilities.debuffs;

public class LowAccuracy extends Debuff {
    // Used by Battle: each monster hit has a 30% chance to miss
    public static final double MISS_CHANCE = 0.3;

    public LowAccuracy() {
        super("Its attacks may miss");
    }
}
