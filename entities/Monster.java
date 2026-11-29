package entities;
import exceptions.InvalidMonsterException;
import variants.Element;
import variants.Variant;

public abstract class Monster extends Entity{
    private Variant variant;

    Monster(Variant variant){
        super(variant.baseHp(), variant.baseAttack());
        this.variant = variant;
    }

    @Override
    public void repr() {
        System.out.println("Name: " + variant.name());
        System.out.println("HP: " + this.getHealthPoints());
        System.out.println("Attack: " + this.getAttackPoints());
        System.out.println("Element: " + this.getElement());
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
