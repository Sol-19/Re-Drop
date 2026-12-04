package variants;
import abilities.Ability;
import abilities.buffs.combos.Berserk;
import abilities.buffs.combos.Crystallize;
import abilities.buffs.combos.Frenzy;
import abilities.buffs.combos.Hibernate;
import abilities.buffs.combos.Ravenous;
import abilities.buffs.combos.Stoneform;
import abilities.buffs.plain.Empower;
import abilities.buffs.plain.Fortify;
import abilities.buffs.plain.Regeneration;
import abilities.debuffs.combos.Bloated;
import abilities.debuffs.combos.Glass;
import abilities.debuffs.combos.Overheat;
import abilities.debuffs.plain.Decay;
import abilities.debuffs.plain.LowPower;
import abilities.debuffs.plain.Vulnerable;
import java.util.List;

public enum Species {
    /*
    Summary:
    Every monster species in the game, with the rules Omnis records for it:
    how many ability slots it has, and which abilities it is allowed to have
    (four buffs and four debuffs each, so every Omnis entry looks the same).

    Allowed abilities are listed as classes (Regeneration.class), not strings,
    so a typo is a compile error instead of a silent bug.
    toString() gives the display name ("Slime"), which is what error messages show.
     */

    // Slime: 2 slots
    SLIME(2, List.of(
        Fortify.class, Regeneration.class, Hibernate.class, Ravenous.class,   // buffs
        Vulnerable.class, Decay.class, LowPower.class, Bloated.class          // debuffs
    )),

    // Wolf: 4 slots
    WOLF(4, List.of(
        Empower.class, Berserk.class, Frenzy.class, Fortify.class,            // buffs
        LowPower.class, Vulnerable.class, Glass.class, Overheat.class         // debuffs
    )),

    // Ghoul: 3 slots
    GHOUL(3, List.of(
        Regeneration.class, Ravenous.class, Frenzy.class, Empower.class,      // buffs
        Decay.class, LowPower.class, Overheat.class, Bloated.class            // debuffs
    )),

    // Golem: 5 slots
    GOLEM(5, List.of(
        Fortify.class, Stoneform.class, Crystallize.class, Hibernate.class,   // buffs
        Vulnerable.class, Decay.class, Glass.class, LowPower.class            // debuffs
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
