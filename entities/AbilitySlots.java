package entities;
import abilities.Ability;
import abilities.AbilityFactory;
import exceptions.HarmlessEditException;
import exceptions.InvalidEditException;
import java.util.ArrayList;
import java.util.List;
import variants.Species;

class AbilitySlots {
    /*
    Summary:
    Holds one monster's ability slots and enforces the edit rules.
    Slot numbers start at 1.

    Package-private: only Monster uses this class. Everything else reads and
    edits abilities through Monster, so Monster always knows when they change.
     */
    private final Species species; // gives the slot count and the allowed abilities
    private final Ability[] abilities; // null means the slot is empty

    // Starting abilities go through the same rules as edits.
    // A broken starting list is a programmer's mistake, not a player's, so it throws IllegalArgumentException.
    AbilitySlots(Species species, Ability... starting) {
        this.species = species;
        this.abilities = new Ability[species.getSlotCount()];
        if (starting.length > abilities.length) {
            throw new IllegalArgumentException("A " + species + " has only " + abilities.length + " slots");
        }
        for (int i = 0; i < starting.length; i++) {
            if (starting[i] == null) {
                throw new IllegalArgumentException("Starting ability " + (i + 1) + " is null");
            }
            try {
                checkAllowed(starting[i]);
            } catch (InvalidEditException | HarmlessEditException e) {
                throw new IllegalArgumentException("Bad starting ability: " + e.getMessage());
            }
            abilities[i] = starting[i];
        }
    }

    // The ability in a slot, or null if the slot is empty
    Ability get(int slot) {
        return abilities[toIndex(slot)];
    }

    // True if any slot holds an ability of this type, e.g. has(Guard.class)
    boolean has(Class<? extends Ability> type) {
        for (Ability ability : abilities) {
            if (type.isInstance(ability)) {
                return true;
            }
        }
        return false;
    }

    // The filled slots in order, as a read-only list
    List<Ability> filled() {
        List<Ability> list = new ArrayList<>();
        for (Ability ability : abilities) {
            if (ability != null) {
                list.add(ability);
            }
        }
        return List.copyOf(list);
    }

    // Puts an ability into an empty slot
    void add(int slot, String name) {
        int index = toIndex(slot);
        if (abilities[index] != null) {
            throw new HarmlessEditException("Slot " + slot + " is not empty");
        }
        abilities[index] = createAllowed(name);
    }

    // Replaces the ability in a filled slot
    void change(int slot, String newName) {
        int index = filledIndex(slot);
        abilities[index] = createAllowed(newName);
    }

    // Empties a filled slot
    void remove(int slot) {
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
            throw new HarmlessEditException("There is no slot " + slot);
        }
        return slot - 1;
    }

    private int filledIndex(int slot) {
        int index = toIndex(slot);
        if (abilities[index] == null) {
            throw new HarmlessEditException("Slot " + slot + " is empty");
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
    // the species must allow it (a rule break), and the monster must not already have it (harmless).
    // (The duplicate check also stops changing an ability into itself.)
    private void checkAllowed(Ability ability) {
        if (!species.isAllowed(ability)) {
            throw new InvalidEditException("A " + species + " can't have " + ability.getName());
        }
        for (Ability existing : abilities) {
            if (existing != null && existing.getName().equals(ability.getName())) {
                throw new HarmlessEditException("Duplicate ability: " + ability.getName());
            }
        }
    }
}
