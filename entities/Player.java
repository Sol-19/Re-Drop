package entities;
import items.weapons.Dagger;
import items.weapons.Weapon;
import java.util.ArrayList;
import java.util.List;

public class Player extends Entity{
    /*
    Summary:
    This is a class for the Player. Its starting stats are the constants below.
    The player starts with the Dagger and no Code Blocks.
    Code Blocks are spent on edits; weapons are found in chests.
     */
    private static final int STARTING_HP = 100;
    private static final int STARTING_ATTACK = 10;

    private int codeBlocks = 0;
    private final List<Weapon> weapons = new ArrayList<>(List.of(new Dagger()));

    public Player(){
        super(STARTING_HP, STARTING_ATTACK);
    }

    public int getCodeBlocks() {
        return codeBlocks;
    }

    public void addCodeBlocks(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Code Blocks to add must be above 0");
        }
        codeBlocks += amount;
    }

    // Uses up one Code Block. Throws if there are none left.
    public void spendCodeBlock() {
        if (codeBlocks == 0) {
            throw new IllegalStateException("No Code Blocks left");
        }
        codeBlocks--;
    }

    // The weapons the player owns, as a read-only list
    public List<Weapon> getWeapons() {
        return List.copyOf(weapons);
    }

    public void addWeapon(Weapon weapon) {
        if (weapon == null) {
            throw new IllegalArgumentException("Weapon can't be null");
        }
        // Each new EarthHammer() is a different object, so compare the classes
        for (Weapon owned : weapons) {
            if (owned.getClass() == weapon.getClass()) {
                throw new IllegalArgumentException("The player already has the " + weapon);
            }
        }
        weapons.add(weapon);
    }

    @Override
    public String toString() {
        return "HP: " + getHealthPoints() + "\n"
             + "Attack: " + getAttackPoints() + "\n"
             + "Code Blocks: " + codeBlocks + "\n"
             + "Weapons: " + weapons;
    }
}
