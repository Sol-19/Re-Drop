package entities;

public abstract class Entity {
    /*
    Summary:
    This is the base class for everything in the game that has HP and attack (the Player and all monsters).
    You can't create an Entity directly, only one of its subclasses.

    Every subclass has to override toString(), which returns the entity's stats as text.

    The constructor is package-private, so code outside the entities package can't call
    new Monster(...) directly. Use MonsterFactory to create monsters instead.

    Encapsulation rules:
    - HP always stays between 0 and maxHealthPoints (setHealthPoints clamps it).
    - Attack can never be negative.
     */
    private int maxHealthPoints;
    private int healthPoints;
    private int attackPoints;

    Entity(int health, int attack) {
        if (health <= 0) {
            throw new IllegalArgumentException("Starting HP must be above 0");
        }
        setAttackPoints(attack);
        this.maxHealthPoints = health;
        this.healthPoints = health;
    }

    @Override
    public abstract String toString();

    public int getHealthPoints() {
        return this.healthPoints;
    }

    public int getMaxHealthPoints() {
        return this.maxHealthPoints;
    }

    public int getAttackPoints() {
        return this.attackPoints;
    }

    public boolean isAlive() {
        return this.healthPoints > 0;
    }

    // Keeps HP between 0 and max: overkill damage stops at 0, overhealing stops at max.
    public void setHealthPoints(int health) {
        this.healthPoints = Math.max(0, Math.min(health, this.maxHealthPoints));
    }

    // Loses HP, never below 0 (BR-13). The player and monsters both take hits through this.
    // A loss of 0 or a hit on a defeated entity does nothing.
    public void takeDamage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage can't be negative");
        }
        if (amount == 0 || !isAlive()) {
            return;
        }
        setHealthPoints(getHealthPoints() - amount);
    }

    // final: the constructor calls this, so a subclass must not override it (code-review R12)
    public final void setAttackPoints(int attackPoints) {
        if (attackPoints < 0) {
            throw new IllegalArgumentException("Attack can't be negative");
        }
        this.attackPoints = attackPoints;
    }

    /*
    Changes max HP but keeps the same HP percentage (50% stays 50%).
    Protected: only subclasses can call this (e.g. a Monster changing variant).
    A living entity never drops to 0 HP just from rounding.
     */
    protected void setMaxHealthPoints(int newMax) {
        if (newMax <= 0) {
            throw new IllegalArgumentException("Max HP must be above 0");
        }
        double percent = (double) this.healthPoints / this.maxHealthPoints;
        int newHealth = (int) Math.round(percent * newMax);
        if (this.healthPoints > 0 && newHealth == 0) {
            newHealth = 1;
        }
        this.maxHealthPoints = newMax;
        this.healthPoints = newHealth;
    }
}
