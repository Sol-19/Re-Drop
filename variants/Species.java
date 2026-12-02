package variants;
import java.util.List;

public enum Species {
    /*
    Summary:
    Every monster species in the game, with the rules Omnis records for it:
    how many ability slots it has, and which abilities it is allowed to have.

    Using an enum instead of a String means a typo (e.g. Species.SLIEM) is a compile error,
    and each species' rules live in exactly one place.

    toString() returns the display name ("Slime"), which is what error messages show.
     */
    SLIME("Slime", 2, List.of(
        "Regeneration", "DoubleStrike", "Guard", "Reflect",
        "Vulnerable", "Recoil", "LifeGift", "Decay")),
    WOLF("Wolf", 4, List.of(
        "Empower", "Counter", "DoubleStrike", "Guard",
        "LowPower", "LowAccuracy", "Slow", "Vulnerable")),
    GHOUL("Ghoul", 3, List.of(
        "Regeneration", "Revive", "Weaken", "DoubleStrike",
        "Decay", "HealBlock", "Slow", "LowAccuracy")),
    GOLEM("Golem", 5, List.of(
        "Guard", "Reflect", "Restore", "Endure",
        "Vulnerable", "Recoil", "ReducedHealth", "Shutdown"));

    private final String displayName;
    private final int slotCount;
    private final List<String> allowedAbilities;

    Species(String displayName, int slotCount, List<String> allowedAbilities) {
        this.displayName = displayName;
        this.slotCount = slotCount;
        this.allowedAbilities = List.copyOf(allowedAbilities); // read-only
    }

    public String getDisplayName() { return displayName; }

    public int getSlotCount() { return slotCount; }

    public List<String> getAllowedAbilities() { return allowedAbilities; }

    public boolean isAllowed(String abilityName) {
        return allowedAbilities.contains(abilityName);
    }

    @Override
    public String toString() { return displayName; }
}
