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
    Turns stats into damage numbers (BR-9, BR-10). Only math: it never tells anyone anything.
    The fight decides when a number is needed and reports what happened.

    Abilities only count here through two interfaces: every DamageTakenModifier and every
    DamageDealtModifier the monster has is multiplied in. It never asks for an ability by name,
    so a new ability (or a combo that implements both) needs no change here.

    Every number is rounded once, at the end, and is never below MIN_DAMAGE.
    It has no state, so every method is static, like Math.

    Only the fights (Fight, Battle, ChimeraBattle) use this class. It's public only because they sit in the
    parent package (Java has no "parent package only" access). Everything outside battle/ goes through a Fight.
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

    // BR-9: (player ATK + weapon power) × effectiveness × every DamageTakenModifier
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

    // BR-10: the monster's ATK × every DamageDealtModifier
    public static int monsterDamage(Monster monster) {
        return monsterDamage(monster, FULL_DAMAGE);
    }

    // BR-10 with a scale, for a boss tuned to hit softer (ChimeraBattle.HIT_SCALE)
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
