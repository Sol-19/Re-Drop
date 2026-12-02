package entities;
import exceptions.InvalidMonsterException;
import variants.Element;
import variants.Variant;
import java.util.List;

public abstract class Monster extends Entity{
    private Variant variant;
    private final AbilitySlots abilities;

    Monster(Variant variant){
        super(variant.getBaseHp(), variant.getBaseAttack());
        this.variant = variant;
        this.abilities = new AbilitySlots(
            variant.getSpecies(), slotCount(), allowedAbilities(), variant.getStartingAbilities());
    }

    // Each species decides how many slots it has
    public abstract int slotCount();

    // Each species decides which buffs and debuffs it can have
    public abstract List<String> allowedAbilities();

    public AbilitySlots getAbilities() {
        return this.abilities;
    }

    @Override
    public void repr() {
        System.out.println("Name: " + variant.getName());
        System.out.println("HP: " + this.getHealthPoints());
        System.out.println("Attack: " + this.getAttackPoints());
        System.out.println("Element: " + this.getElement());
        abilities.print();
    }

    public Variant getVariant(){
        return this.variant;
    }

    public void setVariant(Variant variant) {
        if (!variant.getSpecies().equals(this.variant.getSpecies())) {
            throw new InvalidMonsterException("A " + this.variant.getSpecies() + " can't become a " + variant.getSpecies());
        }
        this.variant = variant;
        this.setAttackPoints(variant.getBaseAttack());
    }

    public Element getElement() {
        return variant.getElement();
    }
}