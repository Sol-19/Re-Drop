package abilities.debuffs;

public class Recoil extends Debuff {
    // Used by Battle: the monster takes 25% of each hit it lands
    public static final double DAMAGE_PERCENT = 0.25;

    public Recoil() {
        super("Takes some damage each time it attacks");
    }
}
