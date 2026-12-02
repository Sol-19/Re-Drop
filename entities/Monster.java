package entities;
import abilities.Ability;
import exceptions.InvalidMonsterException;
import variants.Element;
import variants.Species;
import variants.Variant;
import java.util.List;

public class Monster extends Entity {
    private Variant variant;
    private final AbilitySlots abilities;

    // Package-private: create monsters through MonsterFactory.createMonster(...)
    Monster(Variant variant, Ability... startingAbilities) {
        super(variant.getBaseHp(), variant.getBaseAttack());
        this.variant = variant;
        this.abilities = new AbilitySlots(variant.getSpecies(), startingAbilities);
    }

    public Species getSpecies() {
        return variant.getSpecies();
    }

    // How many ability slots this monster has (from its species)
    public int getSlotCount() {
        return getSpecies().getSlotCount();
    }

    // Which buffs and debuffs this monster can have (from its species)
    public List<Class<? extends Ability>> getAllowedAbilities() {
        return getSpecies().getAllowedAbilities();
    }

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
        if (variant.getSpecies() != this.variant.getSpecies()) {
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
