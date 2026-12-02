package variants;
public abstract class Variant {
    /*
    Summary:
    A variant is one "kind" of a species (e.g. MagmaSlime is a kind of Species.SLIME).
    It holds the stats a monster gets when it becomes this variant.
    Starting abilities are NOT part of a variant: they are given per monster
    in MonsterFactory.createMonster(name, abilities...).

    All fields are private and final: a variant never changes after it is made,
    so other classes can only read it through the getters below.
    This is why MonsterFactory can safely share one object per variant name.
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
        // The variant's name is always its class name, so the two can never disagree
        // (e.g. class MagmaSlime -> name "MagmaSlime").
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
