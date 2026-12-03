package abilities.debuffs;

public class LifeGift extends Debuff {
    // Used by Battle: the player heals 25% of each hit they land
    public static final double HEAL_PERCENT = 0.25;

    public LifeGift() {
        super("Heals the player when the monster takes damage");
    }
}
