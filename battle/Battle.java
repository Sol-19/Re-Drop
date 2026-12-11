package battle;

import battle.combat.DamageCalculator;
import battle.encounters.MonsterEncounter;
import entities.GlitchDecorator;
import entities.Monster;
import entities.Player;

public final class Battle extends Fight { // final, because the constructor calls startAttempt()
    /*
    Summary:
    A fight against a single monster. Fight runs the turns; Battle only says
    how one monster is made, takes its turn and gets glitched.
     */
    private final MonsterEncounter encounter;
    private Monster monster; // made again for each attempt

    public Battle(Player player, MonsterEncounter encounter) {
        super(player);
        if (encounter == null) {
            throw new IllegalArgumentException("A battle needs an encounter");
        }
        this.encounter = encounter;
        startAttempt();
    }

    @Override
    public Monster getMonster() {
        return monster;
    }

    @Override
    public Monster getAttacker() {
        return monster;
    }

    @Override
    public boolean canSelectTarget() {
        return false;
    }

    @Override
    public void selectNextTarget() {
    }

    @Override
    public String getEnemyName() {
        return monster.getSpecies().toString();
    }

    // A fresh monster for each attempt (Fight.startAttempt() makes the edit rules to go with it)
    @Override
    protected void createEnemies() {
        monster = encounter.createMonster();
    }

    @Override
    protected boolean isEnemyDefeated() {
        return !monster.isAlive();
    }

    @Override
    protected void startOfTurnEffects() {
        monster.startTurn();
        enemyChanged();
    }

    @Override
    protected int enemyHit() {
        return hitPlayer(targetName(), DamageCalculator.monsterDamage(monster));
    }

    @Override
    protected String targetName() {
        return getEnemyName();
    }

    @Override
    protected void enemyChanged() {
        getEvents().monsterChanged(monster);
    }

    @Override
    protected void allEnemiesChanged() {
        enemyChanged(); // there's only the one
    }

    // Its next hit loses the battle
    @Override
    protected void glitchEnemy() {
        monster = new GlitchDecorator(monster);
    }
}
