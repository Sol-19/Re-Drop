package battle;

import battle.combat.DamageCalculator;
import battle.encounters.MonsterEncounter;
import entities.GlitchDecorator;
import entities.Monster;
import entities.Player;

public final class Battle extends Fight { // final: the constructor calls startAttempt() (see code-review R12)
    /*
    Summary:
    One fight between the player and one encounter's monster (E1 to E4).
    Fight runs the turns (see Fight for how a fight is driven); Battle only fills in
    what's different about a single monster:
    - a fresh monster from the encounter on every attempt
    - E1's lock: Attack is off while the slime floats (EncounterRule.FLOATING)
    - the monster's own start-of-turn effects and its full-damage hit (BR-7, BR-8, BR-10)
    - a glitch wraps the monster in a GlitchDecorator (BR-25)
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

    // False while E1's monster is still floating (EncounterRule.FLOATING)
    @Override
    public boolean canAttack() {
        return !encounter.isAttackLocked(monster);
    }

    // True when the monster is out of reach and there are no Code Blocks left to change it
    @Override
    public boolean isStuck() {
        return !canAttack() && getPlayer().getCodeBlocks() == 0;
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

    // BR-25: its next hit loses the battle
    @Override
    protected void glitchEnemy() {
        monster = new GlitchDecorator(monster);
    }
}
