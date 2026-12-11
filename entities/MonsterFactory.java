package entities;

import abilities.Ability;
import exceptions.InvalidMonsterException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import variants.Species;
import variants.Variant;
import variants.slime.*;
import variants.wolf.*;
import variants.ghoul.*;
import variants.golem.*;

public final class MonsterFactory {
    /*
    Summary:
    Creates monsters from a variant's exact class name (case-sensitive), for example
    MonsterFactory.createMonster("MagmaSlime", new Fortify()).
     */

    /*
    Every variant in the game, by name. Variants never change, so one shared object per name is safe.
     */
    private static final Map<String, Variant> VARIANTS = new LinkedHashMap<>();

    static {
        List<Variant> all = List.of(
            new MagmaSlime(), new BrineSlime(), new MudSlime(), new AirSlime(),
            new CinderWolf(), new TidalWolf(), new StoneWolf(), new GaleWolf(),
            new EmberGhoul(), new DrownedGhoul(), new GraveGhoul(), new WailingGhoul(),
            new ForgeGolem(), new CoralGolem(), new GraniteGolem(), new StormGolem()
        );
        for (Variant variant : all) {
            VARIANTS.put(variant.getName(), variant);
        }
    }

    private MonsterFactory() {
        // only static methods, never created
    }

    // Every variant of one species, in the list's order (for Omnis's "Of Its Kinds")
    public static List<Variant> variantsOf(Species species) {
        List<Variant> kinds = new ArrayList<>();
        for (Variant variant : VARIANTS.values()) {
            if (variant.getSpecies() == species) {
                kinds.add(variant);
            }
        }
        return List.copyOf(kinds);
    }

    /*
    Returns the variant with this exact name.
    Throws InvalidMonsterException if no variant has that name.
    */
    public static Variant variantByName(String name) {
        Variant variant = VARIANTS.get(name);
        if (variant == null) {
            throw new InvalidMonsterException("No magic answers to the name \"" + name + "\".");
        }
        return variant;
    }

    /*
    Creates a new monster from a variant name, with its starting abilities.
    The starting abilities follow the same rules as edits.
    */
    public static Monster createMonster(String name, Ability... startingAbilities) {
        return new Monster(variantByName(name), startingAbilities);
    }
}
