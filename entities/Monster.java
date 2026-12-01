package entities;
import exceptions.InvalidMonsterException;
import variants.Element;
import variants.Variant;
import java.util.List;

public abstract class Monster extends Entity{
    private Variant variant;
    private final AbilitySlots abilities;

    Monster(Variant variant){
        super(variant.baseHp(), variant.baseAttack());
        this.variant = variant;
        this.abilities = new AbilitySlots(
            variant.species(), slotCount(), allowedAbilities(), variant.startingAbilities());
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
        System.out.println("Name: " + variant.name());
        System.out.println("HP: " + this.getHealthPoints());
        System.out.println("Attack: " + this.getAttackPoints());
        System.out.println("Element: " + this.getElement());
        abilities.print();
    }

    public Variant getVariant(){
        return this.variant;
    }

    public void setVariant(Variant variant) {
        if (!variant.species().equals(this.variant.species())) {
            throw new InvalidMonsterException("A " + this.variant.species() + " can't become a " + variant.species());
        }
        this.variant = variant;
        this.setAttackPoints(variant.baseAttack());
    }

    public Element getElement() {
        return variant.element();
    }
}