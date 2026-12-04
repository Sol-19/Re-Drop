package battle;

import battle.edits.EditResult;
import battle.events.BattleListener;
import battle.events.BattleResult;
import entities.Monster;
import items.weapons.Weapon;

/*
Summary:
What the screens need from a fight, so BattleState can run a normal Battle and the
Chimera's ChimeraBattle the same way. See Battle for how a fight is driven.
In a ChimeraBattle, getMonster() is the part the player has selected, and the
attack and the edits go to that part.
 */
public abstract class Fight {
    public abstract void addListener(BattleListener listener);

    public abstract Weapon getWeapon();

    public abstract Monster getMonster();

    public abstract boolean canAttack();

    public abstract boolean isStuck();

    public abstract boolean isPlayerTurn();

    public abstract boolean isOver();

    public abstract BattleResult getResult();

    public abstract int playerAttack();

    public abstract EditResult changeVariant(String name);

    public abstract EditResult addAbility(int slot, String name);

    public abstract EditResult changeAbility(int slot, String name);

    public abstract EditResult removeAbility(int slot);

    public abstract void resetWarning();

    public abstract int monsterTurn();

    public abstract void retry();
}