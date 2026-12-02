package abilities;

public abstract class BaseAbility implements Ability {
    /*
    Summary:
    Holds the data every ability has. Buff and Debuff extend this.
    Fields are private and final: an ability's name and description never change,
    so they can only be read through the getters.
     */
    private final String name;
    private final String description;

    protected BaseAbility(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(getClass().getSimpleName() + " needs a description");
        }
        // The ability's name is always its class name, so it matches what the player types.
        this.name = getClass().getSimpleName();
        this.description = description;
    }

    @Override
    public String getName() { return name; }

    @Override
    public String getDescription() { return description; }
}
