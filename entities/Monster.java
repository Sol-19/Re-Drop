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
    A monster is a Variant (its kind: element, base HP, base attack) plus its ability slots.

    Monster is the only way to read or edit a monster's abilities. Its max HP is always
    its variant's base HP (BR-27): a variant change keeps the same HP percentage,
    and ability edits never change max HP.

    Abilities never appear here by name. The only ability rule Monster runs itself is
    startTurn: it adds up every TurnStartEffect (BR-7).
     */
    private static final int GLITCHED_STAT = 999; // BR-25: HP and ATK of a glitched monster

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
        return variant.getElement();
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
            throw new InvalidMonsterException("A " + this.variant.getSpecies() + " can't become a " + variant.getSpecies());
        }
        if (variant == this.variant) {
            throw new HarmlessEditException("It is already a " + variant.getName());
        }
        this.variant = variant;
        setMaxHealthPoints(variant.getBaseHp()); // keeps the HP percentage (BR-26)
        this.setAttackPoints(variant.getBaseAttack());
    }

    /*
    The second wrong edit in a battle (BR-25): the monster glitches and becomes overpowered.
    The one place where stored stats break the "base values only" rule (R4):
    the battle ends right after, and a retry builds a new monster.
     */
    public void glitch() {
        setMaxHealthPoints(GLITCHED_STAT);
        setHealthPoints(GLITCHED_STAT);
        setAttackPoints(GLITCHED_STAT);
    }

    // Loses HP, never below 0 (BR-13). A loss of 0 or a hit on a defeated monster does nothing.
    public void takeDamage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage can't be negative");
        }
        if (amount == 0 || !isAlive()) {
            return;
        }
        setHealthPoints(getHealthPoints() - amount);
    }

    /*
    The start of the monster's turn (battle rules BR-7).
    Every TurnStartEffect adds up into one HP change, so their order never matters.
    Each one is a percent of max HP, rounded on its own; a loss is at least 1 HP.
    A combo like Frenzy counts here only for its HP part.
    The change goes through takeDamage, so a loss can defeat the monster before it attacks.
     */
    public void startTurn() {
        int change = 0;
        for (Ability ability : getAbilities()) {
            if (ability instanceof TurnStartEffect effect) {
                double percent = effect.getTurnStartHpPercent();
                int hp = (int) Math.round(Math.abs(percent) * getMaxHealthPoints());
                change += percent > 0 ? hp : -Math.max(1, hp);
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
        return "Name: " + variant.getName() + "\n"
             + "HP: " + getHealthPoints() + "\n"
             + "Attack: " + getAttackPoints() + "\n"
             + "Element: " + getElement() + "\n"
             + abilities;
    }
}
