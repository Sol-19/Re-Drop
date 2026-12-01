package entities;
import abilities.Ability;
import exceptions.InvalidMonsterException;
import variants.Element;
import variants.Variant;
import java.util.List;

public abstract class Monster extends Entity{
    private Variant variant;
    private final Ability[] abilities; // null means the slot is empty

    Monster(Variant variant){
        super(variant.baseHp(), variant.baseAttack());
        this.variant = variant;
        this.abilities = new Ability[slotCount()];
        List<Ability> starting = variant.startingAbilities();
        for (int i = 0; i < starting.size(); i++) {
            abilities[i] = starting.get(i);
        }
    }

    // Each species decides how many slots it has
    public abstract int slotCount();

    @Override
    public void repr() {
        System.out.println("Name: " + variant.name());
        System.out.println("HP: " + this.getHealthPoints());
        System.out.println("Attack: " + this.getAttackPoints());
        System.out.println("Element: " + this.getElement());
        System.out.println("Slots:");
        for (int i = 0; i < abilities.length; i++) {
            String text = abilities[i] == null ? "[Empty]" : abilities[i].name();
            System.out.println("  " + (i + 1) + ". " + text);
        }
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