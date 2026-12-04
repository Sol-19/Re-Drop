package battle;

import battle.combat.DamageCalculator;
import battle.edits.EditResult;
import battle.encounters.Encounter;
import battle.events.BattleResult;
import entities.Chimera;
import entities.ChimeraPart;
import entities.GlitchDecorator;
import entities.Monster;
import entities.MonsterFactory;
import entities.Player;
import variants.Effectiveness;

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

    Damage, edit rules and events are the same classes Battle uses.
    Edits cost 1 Code Block and not the turn; only attacking ends the player's turn.
     */
    /*
    Tuning knob: how much of its damage each Chimera hit does. A simulation (the player has 100 HP
    and 5 to 7 Code Blocks) showed that at 1.0 even the best plan only wins with about 50 HP left
    and a sensible plan loses; at 0.5 a careless fight still loses, a sensible plan wins narrowly
    and a clever one wins with about 70 HP. Change it here if the fight feels too hard or too easy.
     */
    public static final double HIT_SCALE = 0.5;

    private Chimera chimera;          // these are made again for each attempt
    private ChimeraPart selected;
    private ChimeraPart glitchedPart; // null unless a wrong edit corrupted a part (BR-25)

    public ChimeraBattle(Player player, Encounter encounter) {
        super(player, requireChimera(encounter));
        startAttempt();
    }

    // Checked before Fight's constructor runs, so a wrong encounter changes nothing
    private static Encounter requireChimera(Encounter encounter) {
        if (encounter != null && !encounter.isChimera()) {
            throw new IllegalArgumentException("A Chimera battle needs a Chimera encounter");
        }
        return encounter;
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

    // ---- The player's turn: attack ----

    // Hit the selected part with the fight's weapon. Returns the damage of the hit.
    @Override
    public int playerAttack() {
        checkTurn(true);
        ChimeraPart target = selected;
        Monster part = getMonster();
        Effectiveness effectiveness = DamageCalculator.effectiveness(getWeapon(), part);
        int damage = DamageCalculator.playerDamage(getPlayer(), getWeapon(), part, effectiveness);
        part.takeDamage(damage);
        setPlayerTurn(false);
        getEvents().message("You strike the Chimera's " + target.getLabel() + " (" + part.getSpecies() + ") for " + damage + " damage!");
        tellEffectiveness(effectiveness);
        announceIfDestroyed(target);
        partChanged(target);
        selectLivingPart();
        checkEnd();
        return damage;
    }

    // ---- The player's turn: edit the selected part ----

    @Override
    public EditResult changeVariant(String name) {
        return edit(part -> part.setVariant(MonsterFactory.variantByName(name)));
    }

    @Override
    public EditResult addAbility(int slot, String name) {
        return edit(part -> part.addAbility(slot, name));
    }

    @Override
    public EditResult changeAbility(int slot, String name) {
        return edit(part -> part.changeAbility(slot, name));
    }

    @Override
    public EditResult removeAbility(int slot) {
        return edit(part -> part.removeAbility(slot));
    }

    // ---- The Chimera's turn ----

    // Start-of-turn effects of every living part, then one hit from the next part in the rotation.
    // Returns the damage dealt to the player, or 0 if the Chimera fell to its own start-of-turn losses.
    @Override
    public int monsterTurn() {
        checkTurn(false);
        setPlayerTurn(true);
        for (ChimeraPart part : chimera.aliveParts()) {
            chimera.getPart(part).startTurn();
            announceIfDestroyed(part); // a start-of-turn loss (like Decay) can destroy it too
            partChanged(part);
        }
        selectLivingPart();
        checkEnd();
        if (isOver()) {
            return 0;
        }
        return partHit(getNextAttacker());
    }

    // ---- Retry (BR-30, BR-32) ----

    @Override
    public void retry() {
        if (getResult() == BattleResult.VICTORY) {
            throw new IllegalStateException("The battle is already won");
        }
        startAttempt();
        int refund = getStartingCodeBlocks() - getPlayer().getCodeBlocks();
        if (refund > 0) {
            getPlayer().addCodeBlocks(refund);
        }
        setResult(BattleResult.ONGOING);
        setPlayerTurn(true);
        for (ChimeraPart part : ChimeraPart.values()) {
            partChanged(part);
        }
        getEvents().playerChanged(getPlayer());
    }

    // A fresh Chimera for each attempt, with the Head selected
    @Override
    protected void createEnemies() {
        chimera = getEncounter().createChimera();
        glitchedPart = null;
        selected = chimera.firstAlive();
    }

    @Override
    protected boolean isEnemyDefeated() {
        return chimera.isDefeated();
    }

    // ---- Edits ----

    private interface PartEdit {
        void apply(Monster part);
    }

    private EditResult edit(PartEdit change) {
        checkTurn(true);
        ChimeraPart target = selected;
        Monster part = getMonster();
        EditResult outcome = getEditRules().attempt(() -> change.apply(part));
        switch (outcome) {
            case APPLIED -> {
                partChanged(target);
                getEvents().playerChanged(getPlayer());
            }
            case GLITCHED -> glitchPart(target);
            case REFUSED, WARNED -> { } // free: still the player's turn
        }
        return outcome;
    }

    // BR-25: the part becomes overpowered, and it attacks next
    private void glitchPart(ChimeraPart target) {
        setGlitched(true);
        glitchedPart = target;
        chimera.replacePart(target, new GlitchDecorator(chimera.getPart(target)));
        setPlayerTurn(false);
        partChanged(target);
        getEvents().playerChanged(getPlayer());
    }

    // ---- Hits ----

    private int partHit(ChimeraPart attacker) {
        Monster part = chimera.getPart(attacker);
        int damage = DamageCalculator.monsterDamage(part, HIT_SCALE);
        getPlayer().takeDamage(damage);
        chimera.recordAttack(attacker);
        getEvents().message("The Chimera's " + attacker.getLabel() + " (" + part.getSpecies() + ") strikes you for " + damage + " damage!");
        getEvents().playerChanged(getPlayer());
        checkEnd();
        return damage;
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
