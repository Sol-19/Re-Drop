package abilities;

public abstract class Ability {
    /*
    Summary:
    The base class for every monster ability. Every ability extends Buff or Debuff.
    getName() is the class name, and getDescription() is the text shown in Omnis.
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
