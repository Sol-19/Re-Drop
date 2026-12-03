package abilities.debuffs;
import abilities.DamageTakenModifier;

public class Vulnerable extends Debuff implements DamageTakenModifier {
    private static final double MULTIPLIER = 1.5;

    public Vulnerable() {
        super("Takes 1.5x damage");
    }

    @Override
    public double getDamageTakenMultiplier() { return MULTIPLIER; }
}
