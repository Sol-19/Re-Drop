package entities;
import abilities.Ability;
import abilities.debuffs.ReducedHealth;
import exceptions.HarmlessEditException;
import exceptions.InvalidMonsterException;
import variants.Element;
import variants.Species;
import variants.Variant;
import java.util.List;

public class Monster extends Entity {
    /*
    Summary:
    A monster is a Variant (its kind: element, base HP, base attack) plus its ability slots.

    Monster is the only way to read or edit a monster's abilities, so it always knows
    when they change. After every edit or variant change, max HP is worked out again
    from the variant's base HP (ReducedHealth lowers it), keeping the same HP percentage.
     */
    private Variant variant;
    private final AbilitySlots abilities;

    // Package-private: create monsters through MonsterFactory.createMonster(...)
    Monster(Variant variant, Ability... startingAbilities) {
        super(variant.getBaseHp(), variant.getBaseAttack());
        this.variant = variant;
        this.abilities = new AbilitySlots(variant.getSpecies(), startingAbilities);
        recalculateMaxHp(); // a starting ReducedHealth lowers max HP from the start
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

    // The abilities in its filled slots, as a read-only list
    public List<Ability> getAbilities() {
        return abilities.filled();
    }

    // The ability in a slot (starting at 1), or null if the slot is empty
    public Ability getAbility(int slot) {
        return abilities.get(slot);
    }

    // True if this monster has an ability of this type, e.g. has(Guard.class)
    public boolean has(Class<? extends Ability> type) {
        return abilities.has(type);
    }

    public Variant getVariant() {
        return this.variant;
    }

    public Element getElement() {
        return variant.getElement();
    }

    // Puts an ability into an empty slot
    public void addAbility(int slot, String name) {
        abilities.add(slot, name);
        recalculateMaxHp();
    }

    // Replaces the ability in a filled slot
    public void changeAbility(int slot, String newName) {
        abilities.change(slot, newName);
        recalculateMaxHp();
    }

    // Empties a filled slot
    public void removeAbility(int slot) {
        abilities.remove(slot);
        recalculateMaxHp();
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
            throw new InvalidMonsterException("A " + this.variant.getSpecies() + " can't become a " + variant.getSpecies());
        }
        if (variant == this.variant) {
            throw new HarmlessEditException("It is already a " + variant.getName());
        }
        this.variant = variant;
        recalculateMaxHp();
        this.setAttackPoints(variant.getBaseAttack());
    }

    // Max HP always comes from the variant's base HP, never from the current max,
    // so swaps and edits can't stack up wrong numbers.
    private void recalculateMaxHp() {
        double maxHp = variant.getBaseHp();
        if (has(ReducedHealth.class)) {
            maxHp *= ReducedHealth.MAX_HP_MULTIPLIER;
        }
        setMaxHealthPoints((int) Math.round(maxHp));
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
