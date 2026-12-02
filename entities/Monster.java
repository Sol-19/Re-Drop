package entities;
import exceptions.InvalidMonsterException;
import variants.Element;
import variants.Variant;
import java.util.List;

public abstract class Monster extends Entity {
    private Variant variant;
    private final AbilitySlots abilities;

    Monster(Variant variant) {
        super(variant.getBaseHp(), variant.getBaseAttack());
        this.variant = variant;
        this.abilities = new AbilitySlots(
            variant.getSpecies(), getSlotCount(), getAllowedAbilities(), variant.getStartingAbilities());
    }

    // Each species decides how many slots it has
    public abstract int getSlotCount();

    // Each species decides which buffs and debuffs it can have
    public abstract List<String> getAllowedAbilities();

    public AbilitySlots getAbilities() {
        return this.abilities;
    }

    public Variant getVariant() {
        return this.variant;
    }

    public Element getElement() {
        return variant.getElement();
    }

    /*
    Changes this monster into another variant of the same species.
    HP keeps the same percentage (50% stays 50%), attack becomes the new variant's.
    Throws InvalidMonsterException if the variant is from another species.
     */
    public void setVariant(Variant variant) {
        if (!variant.getSpecies().equals(this.variant.getSpecies())) {
            throw new InvalidMonsterException("A " + this.variant.getSpecies() + " can't become a " + variant.getSpecies());
        }
        this.variant = variant;
        this.setMaxHealthPoints(variant.getBaseHp());
        this.setAttackPoints(variant.getBaseAttack());
    }

    @Override
    public String toString() {
        return "Name: " + variant.getName() + "\n"
             + "HP: " + getHealthPoints() + "\n"
             + "Attack: " + getAttackPoints() + "\n"
             + "Element: " + getElement() + "\n"
             + abilities;
    }
}
