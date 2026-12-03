package abilities.buffs;

public class Reflect extends Buff {
    // Used by Battle: the player loses 15% of each hit they land
    public static final double DAMAGE_PERCENT = 0.15;

    public Reflect() {
        super("Reflects part of the damage back to the player");
    }
}
