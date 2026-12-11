package entities;

public abstract class Entity {
    /*
    Summary:
    The base class for everything with HP and attack: the Player and every monster.
    HP always stays between 0 and max HP, and attack is never negative.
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

    // Loses HP, never below 0. A loss of 0 or a hit on a defeated entity does nothing.
    public void takeDamage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage can't be negative");
        }
        if (amount == 0 || !isAlive()) {
            return;
        }
        setHealthPoints(getHealthPoints() - amount);
    }

    // final, because the constructor calls it
    public final void setAttackPoints(int attackPoints) {
        if (attackPoints < 0) {
            throw new IllegalArgumentException("Attack can't be negative");
        }
        this.attackPoints = attackPoints;
    }

    /*
    Changes max HP but keeps the same HP percentage (50% stays 50%).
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
