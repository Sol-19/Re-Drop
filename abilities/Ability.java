package abilities;

public interface Ability {
    /*
    Summary:
    Base type for every monster ability, both buffs and debuffs.
    A monster will hold its abilities as Ability objects (2 per monster, added later).

    name() is the class name, so it always matches what the player types
    (e.g. "Regeneration"). description() is the text shown in Omnis.
     */
    default String name() { return getClass().getSimpleName(); }
    String description();
}
