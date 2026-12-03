package entities;
import abilities.Ability;
import abilities.TurnStartEffect;
import abilities.buffs.Endure;
import abilities.buffs.Restore;
import abilities.buffs.Revive;
import abilities.debuffs.HealBlock;
import abilities.debuffs.ReducedHealth;
import abilities.debuffs.Shutdown;
import exceptions.HarmlessEditException;
import exceptions.InvalidMonsterException;
import variants.Element;
import variants.Species;
import variants.Variant;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Monster extends Entity {
    /*
    Summary:
    A monster is a Variant (its kind: element, base HP, base attack) plus its ability slots.

    Monster is the only way to read or edit a monster's abilities, so it always knows
    when they change. After every edit or variant change, max HP is worked out again
    from the variant's base HP (ReducedHealth lowers it), keeping the same HP percentage.

    All HP loss goes through takeDamage, which checks Endure, Shutdown, Revive and Restore
    in a fixed order. Each of those three "once per battle" abilities is remembered in usedOnce.
    A retry builds a new Monster, so usedOnce starts empty again.
     */
    private static final int GLITCHED_STAT = 999; // BR-25: HP and ATK of a glitched monster

    private Variant variant;
    private final AbilitySlots abilities;
    private final Set<Class<? extends Ability>> usedOnce = new HashSet<>();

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

    /*
    Loses HP, then checks these in order (battle rules BR-14):
    1. Endure:   a hit that would reach 0 leaves 1 HP instead (once)
    2. Shutdown: below 10% of max HP, the monster dies
    3. Revive:   if it died, a 50% chance to come back with 25% of max HP (once)
    4. Restore:  if it lives but dropped below 30%, it heals to full (once)
    HealBlock stops Revive and Restore without using them up.
     */
    public void takeDamage(int amount, Random random) {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage can't be negative");
        }
        if (amount == 0 || !isAlive()) {
            return;
        }
        setHealthPoints(getHealthPoints() - amount);

        if (!isAlive() && canUseOnce(Endure.class)) {
            usedOnce.add(Endure.class);
            setHealthPoints(1);
        }
        if (isAlive() && has(Shutdown.class) && getHealthPoints() < Shutdown.HP_THRESHOLD * getMaxHealthPoints()) {
            setHealthPoints(0);
        }
        if (!isAlive()) {
            if (canUseOnce(Revive.class) && !has(HealBlock.class)) {
                usedOnce.add(Revive.class);
                if (random.nextDouble() < Revive.CHANCE) {
                    setHealthPoints(Math.max(1, (int) Math.round(Revive.HP_PERCENT * getMaxHealthPoints())));
                }
            }
        } else if (canUseOnce(Restore.class) && !has(HealBlock.class)
                && getHealthPoints() < Restore.HP_THRESHOLD * getMaxHealthPoints()) {
            usedOnce.add(Restore.class);
            setHealthPoints(getMaxHealthPoints());
        }
    }

    /*
    The start of the monster's turn (battle rules BR-7).
    Healing (Regeneration) and loss (Decay) are added into one HP change.
    HealBlock cancels the healing part first, so a monster with all three still loses HP.
    A loss of at least 1 HP goes through takeDamage, so Decay can kill.
     */
    public void startTurn(Random random) {
        int heal = 0;
        int loss = 0;
        for (Ability ability : getAbilities()) {
            if (ability instanceof TurnStartEffect effect) {
                double percent = effect.getTurnStartHpPercent();
                int hp = (int) Math.round(Math.abs(percent) * getMaxHealthPoints());
                if (percent > 0) {
                    heal += hp;
                } else {
                    loss += Math.max(1, hp);
                }
            }
        }
        if (has(HealBlock.class)) {
            heal = 0;
        }
        int change = heal - loss;
        if (change > 0) {
            setHealthPoints(getHealthPoints() + change);
        } else if (change < 0) {
            takeDamage(-change, random);
        }
    }

    // True if the monster has this once-per-battle ability and hasn't used it yet
    private boolean canUseOnce(Class<? extends Ability> type) {
        return has(type) && !usedOnce.contains(type);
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
