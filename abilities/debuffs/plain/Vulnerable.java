package abilities.debuffs.plain;
import abilities.Debuff;
import abilities.effects.DamageTakenModifier;

public final class Vulnerable extends Debuff implements DamageTakenModifier {
    private static final double DAMAGE_TAKEN_MULTIPLIER = 1.50;

    public Vulnerable() {
        super("Takes 50% more damage");
    }

    @Override
    public double getDamageTakenMultiplier() { return DAMAGE_TAKEN_MULTIPLIER; }
}
