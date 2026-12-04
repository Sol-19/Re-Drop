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
public interface Fight {
    void addListener(BattleListener listener);

    Weapon getWeapon();

    Monster getMonster();

    boolean canAttack();

    boolean isStuck();

    boolean isPlayerTurn();

    boolean isOver();

    BattleResult getResult();

    int playerAttack();

    EditResult changeVariant(String name);

    EditResult addAbility(int slot, String name);

    EditResult changeAbility(int slot, String name);

    EditResult removeAbility(int slot);

    void resetWarning();

    int monsterTurn();

    void retry();
}