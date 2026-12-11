package battle.combat;

import abilities.Ability;
import abilities.effects.DamageDealtModifier;
import abilities.effects.DamageTakenModifier;
import entities.Monster;
import entities.Player;
import items.weapons.Weapon;
import variants.Effectiveness;

public final class DamageCalculator {
    /*
    Summary:
    Turns stats into damage numbers. Abilities count through the DamageTakenModifier and
    DamageDealtModifier interfaces, never by name. It has no state, so every method is static.
     */
    private static final int MIN_DAMAGE = 1;
    private static final double FULL_DAMAGE = 1.0; // no scaling: a normal monster's hit

    private DamageCalculator() {
        // only static methods, never created
    }

    // How well the weapon's element does against the monster's.
    // The Dagger has no element, so it's never strong or weak.
    public static Effectiveness effectiveness(Weapon weapon, Monster monster) {
        if (!weapon.hasElement()) {
            return Effectiveness.NEUTRAL;
        }
        return monster.getElement().effectivenessAgainst(weapon.getElement());
    }

    // (player ATK + weapon power) × effectiveness × every DamageTakenModifier
    public static int playerDamage(Player player, Weapon weapon, Monster monster,
                                   Effectiveness effectiveness) {
        double damage = player.getAttackPoints() + weapon.getPower();
        damage *= effectiveness.getMultiplier();
        for (Ability ability : monster.getAbilities()) {
            if (ability instanceof DamageTakenModifier modifier) {
                damage *= modifier.getDamageTakenMultiplier();
            }
        }
        return round(damage);
    }

    // The monster's ATK × every DamageDealtModifier
    public static int monsterDamage(Monster monster) {
        return monsterDamage(monster, FULL_DAMAGE);
    }

    // The same, scaled down for a boss that hits softer (ChimeraBattle.HIT_SCALE)
    public static int monsterDamage(Monster monster, double scale) {
        double damage = monster.getAttackPoints() * scale;
        for (Ability ability : monster.getAbilities()) {
            if (ability instanceof DamageDealtModifier modifier) {
                damage *= modifier.getDamageMultiplier();
            }
        }
        return round(damage);
    }

    private static int round(double damage) {
        return Math.max(MIN_DAMAGE, (int) Math.round(damage));
    }
}
