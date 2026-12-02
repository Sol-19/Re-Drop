package abilities;

public interface Ability {
    /*
    Summary:
    The contract every monster ability follows, both buffs and debuffs.
    A monster "implements" its abilities in the game, so this stays an interface.

    getName() is the class name, so it always matches what the player types
    (e.g. "Regeneration"). getDescription() is the text shown in Omnis.

    The shared fields live in BaseAbility; interfaces can't hold fields.
     */
    String getName();
    String getDescription();
}
