package variants;
public abstract class Variant {
    /*
    Summary:
    One kind of a species (MagmaSlime is a kind of Slime) and the stats a monster gets from it.
    A variant never changes after it is made.
     */
    private final String name;
    private final Species species;
    private final Element element;
    private final int baseHp;
    private final int baseAttack;

    protected Variant(Species species, Element element, int baseHp, int baseAttack) {
        if (species == null || element == null) {
            throw new IllegalArgumentException("A variant needs a species and an element");
        }
        if (baseHp <= 0 || baseAttack < 0) {
            throw new IllegalArgumentException("Invalid stats for " + getClass().getSimpleName());
        }
        // The name is always the class name, so the two can never disagree
        this.name = getClass().getSimpleName();
        this.species = species;
        this.element = element;
        this.baseHp = baseHp;
        this.baseAttack = baseAttack;
    }

    public String getName() { return name; }

    public Species getSpecies() { return species; }

    public Element getElement() { return element; }

    public int getBaseHp() { return baseHp; }

    public int getBaseAttack() { return baseAttack; }
}
