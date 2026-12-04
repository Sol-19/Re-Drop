package abilities.buffs.plain;
import abilities.Buff;
import abilities.effects.DamageTakenModifier;

public final class Fortify extends Buff implements DamageTakenModifier {
    private static final double DAMAGE_TAKEN_MULTIPLIER = 0.70;

    public Fortify() {
        super("Takes 30% less damage");
    }

    @Override
    public double getDamageTakenMultiplier() { return DAMAGE_TAKEN_MULTIPLIER; }
}
