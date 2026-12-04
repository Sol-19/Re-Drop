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
    This is the class you use to create monsters. Pass in a variant's exact class name.

    Example:
    Monster slime01 = MonsterFactory.createMonster("MagmaSlime", new Fortify());

    Names are case-sensitive, so "magmaslime" is not found.
    Throws InvalidMonsterException if no variant has that name.
     */

    /*
    VARIANTS: every variant in the game, looked up by its name (its class name).
    Variants are immutable (private final fields, no setters), so one shared object per name is safe.
    To add a new variant, add it to the list below. A LinkedHashMap keeps the list's order.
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
    Example: createMonster("TidalWolf", new Empower(), new Berserk(), new Glass())
    Starting abilities follow the same rules as edits (allowed, no duplicates, enough slots).
    The species (slot count, allowed abilities) comes from the variant.
    */
    public static Monster createMonster(String name, Ability... startingAbilities) {
        return new Monster(variantByName(name), startingAbilities);
    }
}
