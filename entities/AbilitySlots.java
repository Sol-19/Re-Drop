package entities;
import abilities.Ability;
import abilities.AbilityFactory;
import exceptions.InvalidEditException;
import variants.Species;

public class AbilitySlots {
    /*
    Summary:
    Holds one monster's ability slots and enforces the edit rules.
    Slot numbers start at 1.
     */
    private final Species species; // gives the slot count and the allowed abilities
    private final Ability[] abilities; // null means the slot is empty

    // Starting abilities go through the same rules as edits
    AbilitySlots(Species species, Ability... starting) {
        this.species = species;
        this.abilities = new Ability[species.getSlotCount()];
        if (starting.length > abilities.length) {
            throw new InvalidEditException("A " + species + " has only " + abilities.length + " slots");
        }
        for (int i = 0; i < starting.length; i++) {
            if (starting[i] == null) {
                throw new IllegalArgumentException("Starting ability " + (i + 1) + " is null");
            }
            checkAllowed(starting[i]);
            abilities[i] = starting[i];
        }
    }

    // Puts an ability into an empty slot
    public void add(int slot, String name) {
        int index = toIndex(slot);
        if (abilities[index] != null) {
            throw new InvalidEditException("Slot " + slot + " is not empty");
        }
        abilities[index] = createAllowed(name);
    }

    // Replaces the ability in a filled slot
    public void change(int slot, String newName) {
        int index = filledIndex(slot);
        abilities[index] = createAllowed(newName);
    }

    // Empties a filled slot
    public void remove(int slot) {
        abilities[filledIndex(slot)] = null;
    }

    // Lists every slot, e.g. "1. Reflect" or "2. [Empty]"
    @Override
    public String toString() {
        StringBuilder text = new StringBuilder("Slots:");
        for (int i = 0; i < abilities.length; i++) {
            String name = abilities[i] == null ? "[Empty]" : abilities[i].getName();
            text.append("\n  ").append(i + 1).append(". ").append(name);
        }
        return text.toString();
    }

    // Turns a slot number into an array index
    private int toIndex(int slot) {
        if (slot < 1 || slot > abilities.length) {
            throw new InvalidEditException("There is no slot " + slot);
        }
        return slot - 1;
    }

    private int filledIndex(int slot) {
        int index = toIndex(slot);
        if (abilities[index] == null) {
            throw new InvalidEditException("Slot " + slot + " is empty");
        }
        return index;
    }

    // Creates the ability from its name, only if this monster is allowed to receive it
    private Ability createAllowed(String name) {
        Ability newAbility = AbilityFactory.create(name);
        checkAllowed(newAbility);
        return newAbility;
    }

    // The shared rule check for starting abilities and edits:
    // the species must allow it, and the monster must not already have it.
    // (This also stops changing an ability into itself.)
    private void checkAllowed(Ability ability) {
        if (!species.isAllowed(ability)) {
            throw new InvalidEditException("A " + species + " can't have " + ability.getName());
        }
        for (Ability existing : abilities) {
            if (existing != null && existing.getName().equals(ability.getName())) {
                throw new InvalidEditException("Duplicate ability: " + ability.getName());
            }
        }
    }
}