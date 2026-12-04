package entities;
import items.weapons.Dagger;
import items.weapons.Weapon;
import java.util.ArrayList;
import java.util.List;

public class Player extends Entity{
    /*
    Summary:
    This is a class for the Player. There's only one in the whole game (a Singleton), so everything
    gets the same HP, Code Blocks and weapons from Player.getInstance(). Its starting stats are the constants below.
    The player starts with the Dagger (equipped) and no Code Blocks.
    Code Blocks are spent on edits; weapons are found in chests and kept in the inventory.

    One weapon is equipped at a time, and it can only be changed outside a fight (BR-12):
    a Battle takes the equipped weapon when it starts and keeps it, retries included.
     */
    private static final int STARTING_HP = 100;
    private static final int STARTING_ATTACK = 10;

    private static final Player INSTANCE = new Player();

    private int codeBlocks = 0;
    private final List<Weapon> weapons = new ArrayList<>();
    private Weapon equippedWeapon;

    private Player(){
        super(STARTING_HP, STARTING_ATTACK);
        Weapon dagger = new Dagger();
        weapons.add(dagger);
        equippedWeapon = dagger;
    }

    public static Player getInstance() {
        return INSTANCE;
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
        if (owns(weapon)) {
            throw new IllegalArgumentException("The player already has the " + weapon);
        }
        weapons.add(weapon);
    }

    public boolean owns(Weapon weapon) {
        return findOwned(weapon) != null;
    }

    // The player's own copy of a weapon, or null if they don't have it.
    // Each new EarthHammer() is a different object, so this compares the classes
    private Weapon findOwned(Weapon weapon) {
        for (Weapon owned : weapons) {
            if (owned.getClass() == weapon.getClass()) {
                return owned;
            }
        }
        return null;
    }

    public Weapon getEquippedWeapon() {
        return equippedWeapon;
    }

    // Equips one of the player's own weapons. Only call it outside a fight.
    public void equip(Weapon weapon) {
        if (weapon == null) {
            throw new IllegalArgumentException("Weapon can't be null");
        }
        if (!owns(weapon)) {
            throw new IllegalArgumentException("The player doesn't have the " + weapon);
        }
        equippedWeapon = findOwned(weapon);
    }

    @Override
    public String toString() {
        return "HP: " + getHealthPoints() + "\n"
             + "Attack: " + getAttackPoints() + "\n"
             + "Code Blocks: " + codeBlocks + "\n"
             + "Weapons: " + weapons + "\n"
             + "Equipped: " + equippedWeapon;
    }
}
