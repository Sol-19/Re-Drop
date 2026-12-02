package abilities;

public abstract class Ability {
    /*
    Summary:
    The base class for every monster ability, both buffs and debuffs.
    Buff and Debuff extend this, and every actual ability extends one of those.

    Fields are private and final: an ability's name and description never change,
    so they can only be read through the getters.

    getName() is the class name, so it always matches what the player types
    (e.g. "Regeneration"). getDescription() is the text shown in Omnis.
     */
    private final String name;
    private final String description;

    protected Ability(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(getClass().getSimpleName() + " needs a description");
        }
        this.name = getClass().getSimpleName();
        this.description = description;
    }

    public String getName() { return name; }

    public String getDescription() { return description; }
}
