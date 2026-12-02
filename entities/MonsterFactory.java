package entities;

import abilities.Ability;
import exceptions.InvalidMonsterException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import variants.Variant;
import variants.slime.*;
import variants.wolf.*;
import variants.ghoul.*;
import variants.golem.*;

public class MonsterFactory {
    /*
    Summary:
    This is the class you use to create monsters. Pass in a variant's exact class name.

    Example:
    Monster slime01 = MonsterFactory.createMonster("MagmaSlime", new Reflect());

    Names are case-sensitive, so "magmaslime" is not found.
    Throws InvalidMonsterException if no variant has that name.
     */

    /*
    VARIANTS: every variant in the game, looked up by its name (its class name).
    Variants are immutable (private final fields, no setters), so one shared object per name is safe.
    To add a new variant, add it to the list below.
     */
    private static final Map<String, Variant> VARIANTS = new HashMap<>();

    static {
        List<Variant> all = List.of(
            new NormalSlime(), new MagmaSlime(), new BrineSlime(), new MudSlime(), new AirSlime(),
            new NormalWolf(), new CinderWolf(), new TidalWolf(), new StoneWolf(), new GaleWolf(),
            new NormalGhoul(), new EmberGhoul(), new DrownedGhoul(), new GraveGhoul(), new WailingGhoul(),
            new NormalGolem(), new ForgeGolem(), new CoralGolem(), new GraniteGolem(), new StormGolem()
        );
        for (Variant variant : all) {
            VARIANTS.put(variant.getName(), variant);
        }
    }

    /*
    Returns the variant with this exact name.
    Throws InvalidMonsterException if no variant has that name.
    */
    public static Variant variantByName(String name) {
        Variant variant = VARIANTS.get(name);
        if (variant == null) {
            throw new InvalidMonsterException("cannot find symbol: " + name);
        }
        return variant;
    }

    /*
    Creates a new monster from a variant name, with its starting abilities.
    Example: createMonster("TidalWolf", new Empower(), new Guard(), new Counter())
    Starting abilities follow the same rules as edits (allowed, no duplicates, enough slots). Its species (slot count, allowed abilities)
    comes from the variant, so no species subclass is needed.
    */
    public static Monster createMonster(String name, Ability... startingAbilities) {
        return new Monster(variantByName(name), startingAbilities);
    }
}
