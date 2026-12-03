package abilities.buffs;
import abilities.DamageTakenModifier;

public class Weaken extends Buff implements DamageTakenModifier {
    // The player's attacks deal 40% less, which is the same as the monster taking 0.6x damage
    private static final double MULTIPLIER = 0.6;

    public Weaken() {
        super("Lowers the player's ATK by 40%");
    }

    @Override
    public double getDamageTakenMultiplier() { return MULTIPLIER; }
}
