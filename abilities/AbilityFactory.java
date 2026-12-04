package abilities;

import abilities.buffs.Berserk;
import abilities.buffs.Crystallize;
import abilities.buffs.Empower;
import abilities.buffs.Fortify;
import abilities.buffs.Frenzy;
import abilities.buffs.Hibernate;
import abilities.buffs.Ravenous;
import abilities.buffs.Regeneration;
import abilities.buffs.Stoneform;
import abilities.debuffs.Bloated;
import abilities.debuffs.Decay;
import abilities.debuffs.Glass;
import abilities.debuffs.LowPower;
import abilities.debuffs.Overheat;
import abilities.debuffs.Vulnerable;
import exceptions.InvalidEditException;

public class AbilityFactory {
    // Creates a new ability from its exact class name
    public static Ability create(String name) {
        if (name == null) {
            throw new InvalidEditException("cannot find symbol: null");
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
            default -> throw new InvalidEditException("cannot find symbol: " + name);
        };
    }
}
