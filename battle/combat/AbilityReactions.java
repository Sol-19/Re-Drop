package battle.combat;

import abilities.buffs.Counter;
import abilities.buffs.DoubleStrike;
import abilities.buffs.Guard;
import abilities.buffs.Reflect;
import abilities.debuffs.LifeGift;
import abilities.debuffs.LowAccuracy;
import abilities.debuffs.Recoil;
import abilities.debuffs.Slow;
import entities.Monster;
import java.util.Random;

public final class AbilityReactions {
    /*
    Summary:
    What the monster's abilities do during a fight (battle-rules §4): Guard, DoubleStrike,
    LowAccuracy, Reflect, LifeGift, Recoil, Slow and Counter. Each method answers one
    question Battle asks ("does Guard block this hit?", "how many hits this turn?").
    Battle decides when to ask and what to do with the answer, and it reports what happened.
    The abilities about losing or gaining HP on their own (Regeneration, Endure, ...) live in Monster.

    The chances are rolled with the battle's one Random, and only when the monster
    has that ability, so the same seed always plays out the same way (BR-6).

    One is made for each attempt at a fight, together with its monster,
    so Slow's memory starts fresh on a retry (BR-30).

    Only Battle uses this class. It's public only because Battle sits in the parent package
    (Java has no "parent package only" access). Everything outside battle/ goes through Battle.
     */
    private static final int HITS_PER_TURN = 1;

    private final Monster monster;
    private final Random random;
    private boolean restNextTurn = false; // Slow: it attacked, so it rests on its next turn

    public AbilityReactions(Monster monster, Random random) {
        this.monster = monster;
        this.random = random;
    }

    // Guard: a chance to halve a player hit (BR-9)
    public boolean guardBlocks() {
        return monster.has(Guard.class) && random.nextDouble() < Guard.CHANCE;
    }

    // DoubleStrike: how many times the monster hits on its turn (BR-8)
    public int hitsThisTurn() {
        return monster.has(DoubleStrike.class) ? DoubleStrike.HITS : HITS_PER_TURN;
    }

    // LowAccuracy: a chance that one monster hit misses (BR-8)
    public boolean missesHit() {
        return monster.has(LowAccuracy.class) && random.nextDouble() < LowAccuracy.MISS_CHANCE;
    }

    // Reflect and LifeGift, after a player hit that didn't kill the monster (BR-5).
    // They add up into one HP change for the player, so their order never matters (like BR-7).
    // Positive heals the player, negative hurts them, 0 means neither ability is there.
    public int playerHpChangeAfterHit(int damage) {
        int change = 0;
        if (monster.has(LifeGift.class)) {
            change += DamageCalculator.shareOf(LifeGift.HEAL_PERCENT, damage);
        }
        if (monster.has(Reflect.class)) {
            change -= DamageCalculator.shareOf(Reflect.DAMAGE_PERCENT, damage);
        }
        return change;
    }

    // Recoil: the damage the monster takes after landing a hit, or 0 without Recoil (BR-8)
    public int recoilDamage(int damage) {
        if (!monster.has(Recoil.class)) {
            return 0;
        }
        return DamageCalculator.shareOf(Recoil.DAMAGE_PERCENT, damage);
    }

    // Slow: after attacking, the monster rests on its next turn.
    // Ask once per monster turn, right before it attacks. Counter doesn't count.
    public boolean restsThisTurn() {
        if (!monster.has(Slow.class)) {
            restNextTurn = false;
            return false;
        }
        if (restNextTurn) {
            restNextTurn = false;
            return true;
        }
        restNextTurn = true; // it attacks now, so it rests next time
        return false;
    }

    // Counter: the monster bites back after an applied edit.
    // Asked after the edit, so removing Counter stops it.
    public boolean countersEdit() {
        return monster.has(Counter.class);
    }
}
