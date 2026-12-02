package entities;
import abilities.Ability;
import abilities.AbilityFactory;
import exceptions.InvalidEditException;
import java.util.List;

public class AbilitySlots {
    /*
    Summary:
    Holds one monster's ability slots and enforces the edit rules.
    Slot numbers start at 1.
     */
    private final String species;
    private final List<String> allowed;
    private final Ability[] abilities; // null means the slot is empty

    AbilitySlots(String species, int slotCount, List<String> allowed, List<Ability> starting) {
        this.species = species;
        this.allowed = allowed;
        this.abilities = new Ability[slotCount];
        for (int i = 0; i < starting.size(); i++) {
            abilities[i] = starting.get(i);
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

    // Creates the ability only if this monster is allowed to receive it
    private Ability createAllowed(String name) {
        Ability newAbility = AbilityFactory.create(name);
        if (!allowed.contains(name)) {
            throw new InvalidEditException("A " + species + " can't have " + name);
        }
        // This also stops changing an ability into itself
        for (Ability ability : abilities) {
            if (ability != null && ability.getName().equals(name)) {
                throw new InvalidEditException("Duplicate ability: " + name);
            }
        }
        return newAbility;
    }
}