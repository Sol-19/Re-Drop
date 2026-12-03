package battle.combat;

import abilities.Ability;
import abilities.DamageDealtModifier;
import abilities.DamageTakenModifier;
import abilities.buffs.Guard;
import entities.Monster;
import entities.Player;
import items.weapons.Weapon;
import variants.Effectiveness;

public final class DamageCalculator {
    /*
    Summary:
    Turns stats into damage numbers (BR-9, BR-10). Only math: it never rolls a chance
    and never tells anyone anything. Battle and AbilityReactions decide when a number
    is needed, roll any chances, and report what happened.

    Every number is rounded once, at the end, and is never below MIN_DAMAGE.
    It has no state, so every method is static, like Math.

    Only Battle uses this class. It's public only because Battle sits in the parent package
    (Java has no "parent package only" access). Everything outside battle/ goes through Battle.
     */
    private static final int MIN_DAMAGE = 1;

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

    // BR-9: (player ATK + weapon power) × effectiveness × every DamageTakenModifier,
    // then halved if Guard blocked (the roll happens in AbilityReactions)
    public static int playerDamage(Player player, Weapon weapon, Monster monster,
                                   Effectiveness effectiveness, boolean guarded) {
        double damage = player.getAttackPoints() + weapon.getPower();
        damage *= effectiveness.getMultiplier();
        for (Ability ability : monster.getAbilities()) {
            if (ability instanceof DamageTakenModifier modifier) {
                damage *= modifier.getDamageTakenMultiplier();
            }
        }
        if (guarded) {
            damage *= Guard.DAMAGE_MULTIPLIER;
        }
        return round(damage);
    }

    // BR-10: the monster's ATK × every DamageDealtModifier
    public static int monsterDamage(Monster monster) {
        double damage = monster.getAttackPoints();
        for (Ability ability : monster.getAbilities()) {
            if (ability instanceof DamageDealtModifier modifier) {
                damage *= modifier.getDamageMultiplier();
            }
        }
        return round(damage);
    }

    // A share of a hit, for Reflect, LifeGift and Recoil, e.g. shareOf(0.25, 40) is 10
    public static int shareOf(double percent, int damage) {
        return round(percent * damage);
    }

    private static int round(double damage) {
        return Math.max(MIN_DAMAGE, (int) Math.round(damage));
    }
}
