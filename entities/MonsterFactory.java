package entities;

import exceptions.InvalidMonsterException;
import variants.slime.*;
import variants.wolf.*;
import variants.ghoul.*;
import variants.golem.*;

public class MonsterFactory{
    /*
    Summary:
    This is the class you use to create monsters. Pass in an element and a monster type,
    then call getEntity() to get the monster back.

    Example:
    Entity slime01 = new MonsterFactory("fire", "slime").getEntity();

    Valid elements: fire, water, earth, wind, none
    Valid monster types: slime
    NOTE: entity2, entity3 and entity4 are placeholders and still create a Slime for now.

    Throws InvalidMonsterException if the monster type or the element does not exist.
     */
    Monster newentity;
    public MonsterFactory(String element, String entity) throws InvalidMonsterException{
        switch (entity){
            case "slime":
                newentity = new Slime(slimeVariant(element));
                break;
            case "wolf":
                newentity = new Wolf(wolfVariant(element));
                break;
            case "ghoul":
                newentity = new Ghoul(ghoulVariant(element));
                break;
            case "golem":
                newentity = new Golem(golemVariant(element));
                break;
            default:
                throw new InvalidMonsterException("The entity "+entity+" does not exist in our game gng");
        }
    }

    public Monster getEntity(){
        return this.newentity;
    }

    public static SlimeVariant slimeVariant(String element) {
        return switch (element) {
            case "fire" -> new FireSlime();
            case "water" -> new WaterSlime();
            case "earth" -> new EarthSlime();
            case "wind" -> new WindSlime();
            case "none", "normal" -> new NormalSlime();
            default -> throw new InvalidMonsterException("The element " + element + " does not exist in our game gng");
        };
    }

    public static WolfVariant wolfVariant(String element) {
        return switch (element) {
            case "fire" -> new FireWolf();
            case "water" -> new WaterWolf();
            case "earth" -> new EarthWolf();
            case "wind" -> new WindWolf();
            case "none", "normal" -> new NormalWolf();
            default -> throw new InvalidMonsterException("The element " + element + " does not exist in our game gng");
        };
    }

    public static GhoulVariant ghoulVariant(String element) {
        return switch (element) {
            case "fire" -> new FireGhoul();
            case "water" -> new WaterGhoul();
            case "earth" -> new EarthGhoul();
            case "wind" -> new WindGhoul();
            case "none", "normal" -> new NormalGhoul();
            default -> throw new InvalidMonsterException("The element " + element + " does not exist in our game gng");
        };
    }

    public static GolemVariant golemVariant(String element) {
        return switch (element) {
            case "fire" -> new FireGolem();
            case "water" -> new WaterGolem();
            case "earth" -> new EarthGolem();
            case "wind" -> new WindGolem();
            case "none", "normal" -> new NormalGolem();
            default -> throw new InvalidMonsterException("The element " + element + " does not exist in our game gng");
        };
    }

}
