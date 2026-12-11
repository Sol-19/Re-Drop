package entities;
import abilities.Ability;
import abilities.effects.TurnStartEffect;
import exceptions.HarmlessEditException;
import exceptions.InvalidMonsterException;
import variants.Element;
import variants.Species;
import variants.Variant;
import java.util.List;

public class Monster extends Entity {
    /*
    Summary:
    A monster is a Variant (its element, base HP and base attack) plus its ability slots.
    It is the only way to read or edit a monster's abilities.
     */
    private Variant variant;
    private final AbilitySlots abilities;

    // Package-private: create monsters through MonsterFactory.createMonster(...)
    Monster(Variant variant, Ability... startingAbilities) {
        super(variant.getBaseHp(), variant.getBaseAttack());
        this.variant = variant;
        this.abilities = new AbilitySlots(variant.getSpecies(), startingAbilities);
    }

    public Species getSpecies() {
        return getVariant().getSpecies();
    }

    // How many ability slots this monster has (from its species)
    public int getSlotCount() {
        return getSpecies().getSlotCount();
    }

    // Which buffs and debuffs this monster can have (from its species)
    public List<Class<? extends Ability>> getAllowedAbilities() {
        return getSpecies().getAllowedAbilities();
    }

    // The abilities in its filled slots, as a read-only list
    public List<Ability> getAbilities() {
        return abilities.filled();
    }

    // The ability in a slot (starting at 1), or null if the slot is empty
    public Ability getAbility(int slot) {
        return abilities.get(slot);
    }

    public Variant getVariant() {
        return this.variant;
    }

    public Element getElement() {
        return getVariant().getElement();
    }

    // Only a GlitchDecorator is glitched
    public boolean isGlitched() {
        return false;
    }

    // Puts an ability into an empty slot
    public void addAbility(int slot, String name) {
        abilities.add(slot, name);
    }

    // Replaces the ability in a filled slot
    public void changeAbility(int slot, String newName) {
        abilities.change(slot, newName);
    }

    // Empties a filled slot
    public void removeAbility(int slot) {
        abilities.remove(slot);
    }

    /*
    Changes this monster into another variant of the same species.
    HP keeps the same percentage (50% stays 50%), attack becomes the new variant's.
    Throws InvalidMonsterException if the variant is from another species,
    and HarmlessEditException if it already is that variant.
     */
    public void setVariant(Variant variant) {
        if (variant == null) {
            throw new IllegalArgumentException("Variant can't be null");
        }
        if (variant.getSpecies() != this.variant.getSpecies()) {
            throw new InvalidMonsterException("A " + this.variant.getSpecies() + " can't take the form of a " + variant.getSpecies() + ".");
        }
        if (variant == this.variant) {
            throw new HarmlessEditException("It already has its " + variant.getName() + " form.");
        }
        this.variant = variant;
        setMaxHealthPoints(variant.getBaseHp()); // keeps the HP percentage
        this.setAttackPoints(variant.getBaseAttack());
    }

    /*
    The start of the monster's turn: every TurnStartEffect adds up into one HP change.
    A loss goes through takeDamage, so it can defeat the monster before it attacks.
     */
    public void startTurn() {
        int change = 0;
        for (Ability ability : getAbilities()) {
            if (ability instanceof TurnStartEffect effect) {
                double percent = effect.getTurnStartHpPercent();
                int hp = (int) Math.round(Math.abs(percent) * getMaxHealthPoints());
                if (percent > 0) {
                    change += hp;
                } else if (percent < 0) {
                    change -= Math.max(1, hp); // a loss is at least 1 HP; a 0% effect does nothing
                }
            }
        }
        if (change > 0) {
            setHealthPoints(getHealthPoints() + change); // clamped to max HP
        } else if (change < 0) {
            takeDamage(-change);
        }
    }

    @Override
    public String toString() {
        return "Name: " + getVariant().getName() + "\n"
             + "HP: " + getHealthPoints() + "\n"
             + "Attack: " + getAttackPoints() + "\n"
             + "Element: " + getElement() + "\n"
             + slotsText();
    }

    // Lists every slot, e.g. "1. Fortify" or "2. [Empty]"
    private String slotsText() {
        StringBuilder text = new StringBuilder("Slots:");
        for (int slot = 1; slot <= getSlotCount(); slot++) {
            Ability ability = getAbility(slot);
            text.append("\n  ").append(slot).append(". ").append(ability == null ? "[Empty]" : ability.getName());
        }
        return text.toString();
    }
}
