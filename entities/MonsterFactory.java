package entities;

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
    Monster slime01 = MonsterFactory.createMonster("FireSlime");

    Names are case-sensitive, so "fireslime" is not found.
    Throws InvalidMonsterException if no variant has that name.
     */

    /*
    VARIANTS: every variant in the game, looked up by its name (its class name).
    Variants only return constants, so one shared object per name is safe.
    To add a new variant, add it to the list below.
     */
    private static final Map<String, Variant> VARIANTS = new HashMap<>();

    static {
        List<Variant> all = List.of(
            new NormalSlime(), new FireSlime(), new WaterSlime(), new EarthSlime(), new WindSlime(),
            new NormalWolf(), new FireWolf(), new WaterWolf(), new EarthWolf(), new WindWolf(),
            new NormalGhoul(), new FireGhoul(), new WaterGhoul(), new EarthGhoul(), new WindGhoul(),
            new NormalGolem(), new FireGolem(), new WaterGolem(), new EarthGolem(), new WindGolem()
        );
        for (Variant variant : all) {
            VARIANTS.put(variant.name(), variant);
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
    Creates a new monster of the right species from a variant name.
     */
    public static Monster createMonster(String name) {
        Variant variant = variantByName(name);
        if (variant instanceof SlimeVariant v) return new Slime(v);
        if (variant instanceof WolfVariant v) return new Wolf(v);
        if (variant instanceof GhoulVariant v) return new Ghoul(v);
        if (variant instanceof GolemVariant v) return new Golem(v);
        throw new InvalidMonsterException("No monster species for variant: " + name);
    }
}
