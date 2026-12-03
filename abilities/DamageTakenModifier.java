package abilities;

public interface DamageTakenModifier {
    /*
    Summary:
    For abilities that change how much damage the monster takes from the player's attacks.
    The battle multiplies the damage by every one it finds (Vulnerable 1.5, Weaken 0.6).
     */
    double getDamageTakenMultiplier();
}
