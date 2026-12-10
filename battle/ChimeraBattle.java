package battle;

import battle.combat.DamageCalculator;
import battle.encounters.ChimeraEncounter;
import entities.Chimera;
import entities.ChimeraPart;
import entities.GlitchDecorator;
import entities.Monster;
import entities.Player;
import java.util.List;

public final class ChimeraBattle extends Fight { // final: the constructor calls startAttempt() (see code-review R12)
    /*
    Summary:
    The final fight: the player against the Chimera's three parts. It follows the same
    rules as Battle (turn order, Code Blocks, the weapon lock, the glitch), with these differences:

    - The player selects a part (selectPart). The attack and every edit go to the selected part.
      getMonster() is that part, so a screen written for one monster keeps working.
    - The Chimera's turn: every living part runs its start-of-turn effects (BR-7), then ONE part
      attacks. The attacker is a fixed rotation Head -> Upper body -> Lower body, skipping
      destroyed parts. getNextAttacker() tells the player who it will be. Nothing is random (BR-6).
    - A destroyed part can't be selected, attacked or edited, and its abilities stop.
    - The player wins when every part is destroyed.
    - Its hits do HIT_SCALE of the part's damage (see the tuning note below).
    - A glitch (a second wrong edit) corrupts the selected part. It attacks next, and that hit loses the fight.

    Fight runs the turns, the edits, the glitch and retry the same way it does for Battle;
    ChimeraBattle only fills in the parts above.
     */
    /*
    Tuning knob: how much of its damage each Chimera hit does. A simulation (the player has 100 HP
    and 5 to 7 Code Blocks) showed that at 1.0 even the best plan only wins with about 50 HP left
    and a sensible plan loses; at 0.5 a careless fight still loses, a sensible plan wins narrowly
    and a clever one wins with about 70 HP. Change it here if the fight feels too hard or too easy.
     */
    public static final double HIT_SCALE = 0.5;

    private final ChimeraEncounter encounter;
    private Chimera chimera;          // these are made again for each attempt
    private ChimeraPart selected;
    private ChimeraPart glitchedPart; // null unless a wrong edit corrupted a part (BR-25)

    public ChimeraBattle(Player player, ChimeraEncounter encounter) {
        super(player);
        if (encounter == null) {
            throw new IllegalArgumentException("A Chimera battle needs an encounter");
        }
        this.encounter = encounter;
        startAttempt();
    }

    public Chimera getChimera() {
        return chimera;
    }

    public Monster getPart(ChimeraPart part) {
        return chimera.getPart(part);
    }

    // ---- The selected part ----

    public ChimeraPart getSelectedPart() {
        return selected;
    }

    // The part the attack and the edits go to. A destroyed part can't be selected.
    public void selectPart(ChimeraPart part) {
        if (part == null) {
            throw new IllegalArgumentException("Select a part of the Chimera");
        }
        if (isOver()) {
            throw new IllegalStateException("The battle is over");
        }
        if (!chimera.isAlive(part)) {
            throw new IllegalStateException("The " + part.getLabel() + " is already destroyed");
        }
        selected = part;
        getEvents().monsterChanged(getMonster());
    }

    @Override
    public boolean canSelectTarget() {
        return true;
    }

    @Override
    public void selectNextTarget() {
        List<ChimeraPart> alive = chimera.aliveParts();
        selectPart(alive.get((alive.indexOf(selected) + 1) % alive.size()));
    }

    @Override
    public String getEnemyName() {
        return "Chimera";
    }

    @Override
    public Monster getMonster() {
        return chimera.getPart(selected);
    }

    // Who attacks on the Chimera's next turn, so the player can plan. Null if it is defeated.
    public ChimeraPart getNextAttacker() {
        if (glitchedPart != null && chimera.isAlive(glitchedPart)) {
            return glitchedPart;
        }
        return chimera.nextAttacker();
    }

    // ---- State ----

    @Override
    public boolean canAttack() {
        return true; // there is always a living part to hit while the fight is on
    }

    @Override
    public boolean isStuck() {
        return false; // out of Code Blocks, the player can still attack
    }

    // A fresh Chimera for each attempt, with the Head selected
    @Override
    protected void createEnemies() {
        chimera = encounter.createChimera();
        glitchedPart = null;
        selected = chimera.firstAlive();
    }

    @Override
    protected boolean isEnemyDefeated() {
        return chimera.isDefeated();
    }

    // Every living part, in order. A start-of-turn loss (like Decay) can destroy one.
    @Override
    protected void startOfTurnEffects() {
        for (ChimeraPart part : chimera.aliveParts()) {
            chimera.getPart(part).startTurn();
            announceIfDestroyed(part);
            partChanged(part);
        }
        selectLivingPart();
    }

    // One hit from the next part in the rotation (or the glitched part), at HIT_SCALE of its damage
    @Override
    protected int enemyHit() {
        ChimeraPart attacker = getNextAttacker();
        int damage = hitPlayer(partName(attacker), DamageCalculator.monsterDamage(chimera.getPart(attacker), HIT_SCALE));
        chimera.recordAttack(attacker);
        return damage;
    }

    @Override
    protected String targetName() {
        return partName(selected);
    }

    // The selected part was hit or edited. A hit can destroy it: then the next living part is selected.
    // (An edit can't: a variant swap leaves a living part at least 1 HP.)
    @Override
    protected void enemyChanged() {
        announceIfDestroyed(selected);
        partChanged(selected);
        selectLivingPart();
    }

    @Override
    protected void allEnemiesChanged() {
        for (ChimeraPart part : ChimeraPart.values()) {
            partChanged(part);
        }
    }

    // BR-25: the selected part becomes overpowered, and it attacks next
    @Override
    protected void glitchEnemy() {
        glitchedPart = selected;
        chimera.replacePart(selected, new GlitchDecorator(getMonster()));
    }

    // How the messages name a part, after "the": "Chimera's Head (Ghoul)"
    private String partName(ChimeraPart part) {
        return "Chimera's " + part.getLabel() + " (" + chimera.getPart(part).getSpecies() + ")";
    }

    // Only call it for a part that was alive before the hit or the loss, so it's said once
    private void announceIfDestroyed(ChimeraPart part) {
        if (!chimera.isAlive(part)) {
            getEvents().message("The Chimera's " + part.getLabel() + " is destroyed!");
        }
    }

    // Tells the listeners about a part, and about getMonster() too if it is the selected one
    private void partChanged(ChimeraPart part) {
        getEvents().partChanged(part, chimera.getPart(part));
        if (part == selected) {
            getEvents().monsterChanged(chimera.getPart(part));
        }
    }

    // If the selected part was destroyed, selects the next living one
    private void selectLivingPart() {
        if (!chimera.isAlive(selected) && !chimera.isDefeated()) {
            selected = chimera.firstAlive();
            getEvents().monsterChanged(getMonster());
        }
    }
}
