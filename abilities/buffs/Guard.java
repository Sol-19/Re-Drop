package abilities.buffs;

public class Guard extends Buff {
    // Used by Battle: a 35% chance to halve a player hit
    public static final double CHANCE = 0.35;
    public static final double DAMAGE_MULTIPLIER = 0.5;

    public Guard() {
        super("May block part of an attack");
    }
}
