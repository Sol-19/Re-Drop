package variants;
import abilities.Ability;
import abilities.buffs.*;
import abilities.debuffs.*;
import java.util.List;

public enum Species {
    /*
    Summary:
    Every monster species in the game, with the rules Omnis records for it:
    how many ability slots it has, and which abilities it is allowed to have.

    Allowed abilities are listed as classes (Regeneration.class), not strings,
    so a typo is a compile error instead of a silent bug.
    toString() gives the display name ("Slime"), which is what error messages show.
     */

    // Slime: 2 slots
    SLIME(2, List.of(
        Regeneration.class, DoubleStrike.class, Guard.class, Reflect.class,  // buffs
        Vulnerable.class, Recoil.class, LifeGift.class, Decay.class          // debuffs
    )),

    // Wolf: 4 slots
    WOLF(4, List.of(
        Empower.class, Counter.class, DoubleStrike.class, Guard.class,       // buffs
        LowPower.class, LowAccuracy.class, Slow.class, Vulnerable.class      // debuffs
    )),

    // Ghoul: 3 slots
    GHOUL(3, List.of(
        Regeneration.class, Revive.class, Weaken.class, DoubleStrike.class,  // buffs
        Decay.class, HealBlock.class, Slow.class, LowAccuracy.class          // debuffs
    )),

    // Golem: 5 slots
    GOLEM(5, List.of(
        Guard.class, Reflect.class, Restore.class, Endure.class,             // buffs
        Vulnerable.class, Recoil.class, ReducedHealth.class, Shutdown.class  // debuffs
    ));

    private final int slotCount;
    private final List<Class<? extends Ability>> allowedAbilities;

    Species(int slotCount, List<Class<? extends Ability>> allowedAbilities) {
        this.slotCount = slotCount;
        this.allowedAbilities = allowedAbilities; // List.of is already read-only
    }

    public int getSlotCount() { return slotCount; }

    public List<Class<? extends Ability>> getAllowedAbilities() { return allowedAbilities; }

    public boolean isAllowed(Ability ability) {
        return allowedAbilities.contains(ability.getClass());
    }

    // SLIME -> "Slime"
    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}
