package abilities;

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
import exceptions.InvalidEditException;

public final class AbilityFactory {
    private AbilityFactory() {
        // only static methods, never created
    }

    // Creates a new ability from its exact class name
    public static Ability create(String name) {
        if (name == null) {
            throw new InvalidEditException("No magic answers to an empty name.");
        }
        return switch (name) {
            // buffs
            case "Empower" -> new Empower();
            case "Fortify" -> new Fortify();
            case "Regeneration" -> new Regeneration();
            case "Berserk" -> new Berserk();
            case "Stoneform" -> new Stoneform();
            case "Frenzy" -> new Frenzy();
            case "Hibernate" -> new Hibernate();
            case "Crystallize" -> new Crystallize();
            case "Ravenous" -> new Ravenous();
            // debuffs
            case "LowPower" -> new LowPower();
            case "Vulnerable" -> new Vulnerable();
            case "Decay" -> new Decay();
            case "Glass" -> new Glass();
            case "Overheat" -> new Overheat();
            case "Bloated" -> new Bloated();
            default -> throw new InvalidEditException("No magic answers to the name \"" + name + "\".");
        };
    }
}
