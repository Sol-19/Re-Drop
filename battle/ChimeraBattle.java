package battle;

import battle.combat.DamageCalculator;
import battle.edits.EditResult;
import battle.edits.EditRules;
import battle.encounters.Encounter;
import battle.encounters.EncounterRule;
import battle.events.BattleEvents;
import battle.events.BattleListener;
import battle.events.BattleResult;
import entities.Chimera;
import entities.ChimeraPart;
import entities.GlitchDecorator;
import entities.Monster;
import entities.MonsterFactory;
import entities.Player;
import items.weapons.Weapon;
import variants.Effectiveness;

public class ChimeraBattle implements Fight {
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

    private final Player player;
    private final Encounter encounter;
    private final Weapon weapon;          // locked for the whole fight (BR-12)
    private final int startingCodeBlocks; // given back on a retry (BR-30)
    private final BattleEvents events = new BattleEvents();
    private Chimera chimera;              // these are made again for each attempt
    private EditRules editRules;
    private ChimeraPart selected;
    private ChimeraPart glitchedPart;     // null unless a wrong edit corrupted a part (BR-25)
    private BattleResult result = BattleResult.ONGOING;
    private boolean playerTurn = true;

    public ChimeraBattle(Player player, Encounter encounter) {
        if (player == null || encounter == null || !encounter.isChimera()) {
            throw new IllegalArgumentException("A Chimera battle needs a player and a Chimera encounter");
        }
        this.player = player;
        this.encounter = encounter;
        this.weapon = player.getEquippedWeapon();
        this.startingCodeBlocks = player.getCodeBlocks();
        startAttempt();
        player.setHealthPoints(player.getMaxHealthPoints()); // BR-1
    }

    @Override
    public void addListener(BattleListener listener) {
        events.add(listener);
    }

    @Override
    public Weapon getWeapon() {
        return weapon;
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
        events.monsterChanged(getMonster());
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

    @Override
    public boolean isPlayerTurn() {
        return playerTurn;
    }

    @Override
    public boolean isOver() {
        return result != BattleResult.ONGOING;
    }

    @Override
    public BattleResult getResult() {
        return result;
    }

    // ---- The player's turn: attack ----

    // Hit the selected part with the fight's weapon. Returns the damage of the hit.
    @Override
    public int playerAttack() {
        checkTurn(true);
        ChimeraPart target = selected;
        Monster part = getMonster();
        Effectiveness effectiveness = DamageCalculator.effectiveness(weapon, part);
        int damage = DamageCalculator.playerDamage(player, weapon, part, effectiveness);
        part.takeDamage(damage);
        playerTurn = false;
        events.message("You strike the Chimera's " + target.getLabel() + " (" + part.getSpecies() + ") for " + damage + " damage!");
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

    @Override
    public void resetWarning() {
        editRules.resetWarning();
    }

    // ---- The Chimera's turn ----

    // Start-of-turn effects of every living part, then one hit from the next part in the rotation.
    // Returns the damage dealt to the player, or 0 if the Chimera fell to its own start-of-turn losses.
    @Override
    public int monsterTurn() {
        checkTurn(false);
        playerTurn = true;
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
        if (result == BattleResult.VICTORY) {
            throw new IllegalStateException("The battle is already won");
        }
        startAttempt();
        player.setHealthPoints(player.getMaxHealthPoints());
        int refund = startingCodeBlocks - player.getCodeBlocks();
        if (refund > 0) {
            player.addCodeBlocks(refund);
        }
        result = BattleResult.ONGOING;
        playerTurn = true;
        for (ChimeraPart part : ChimeraPart.values()) {
            partChanged(part);
        }
        events.playerChanged(player);
    }

    private void startAttempt() {
        chimera = encounter.createChimera();
        editRules = new EditRules(player, EncounterRule.NONE, events);
        glitchedPart = null;
        selected = chimera.firstAlive();
    }

    // ---- Edits ----

    private interface PartEdit {
        void apply(Monster part);
    }

    private EditResult edit(PartEdit change) {
        checkTurn(true);
        ChimeraPart target = selected;
        Monster part = getMonster();
        EditResult outcome = editRules.attempt(() -> change.apply(part));
        switch (outcome) {
            case APPLIED -> {
                partChanged(target);
                events.playerChanged(player);
            }
            case GLITCHED -> glitchPart(target);
            case REFUSED, WARNED -> { } // free: still the player's turn
        }
        return outcome;
    }

    // BR-25: the part becomes overpowered, and it attacks next
    private void glitchPart(ChimeraPart target) {
        glitchedPart = target;
        chimera.replacePart(target, new GlitchDecorator(chimera.getPart(target)));
        playerTurn = false;
        partChanged(target);
        events.playerChanged(player);
    }

    // ---- Hits and the end ----

    private int partHit(ChimeraPart attacker) {
        Monster part = chimera.getPart(attacker);
        int damage = DamageCalculator.monsterDamage(part, HIT_SCALE);
        player.takeDamage(damage);
        chimera.recordAttack(attacker);
        events.message("The Chimera's " + attacker.getLabel() + " (" + part.getSpecies() + ") strikes you for " + damage + " damage!");
        events.playerChanged(player);
        checkEnd();
        return damage;
    }

    private void tellEffectiveness(Effectiveness effectiveness) {
        switch (effectiveness) {
            case SUPER_EFFECTIVE -> events.message("The elements are on your side!");
            case NOT_VERY_EFFECTIVE -> events.message("Its element resists your weapon...");
            case NEUTRAL -> { }
        }
    }

    // Only call it for a part that was alive before the hit or the loss, so it's said once
    private void announceIfDestroyed(ChimeraPart part) {
        if (!chimera.isAlive(part)) {
            events.message("The Chimera's " + part.getLabel() + " is destroyed!");
        }
    }

    // Tells the listeners about a part, and about getMonster() too if it is the selected one
    private void partChanged(ChimeraPart part) {
        events.partChanged(part, chimera.getPart(part));
        if (part == selected) {
            events.monsterChanged(chimera.getPart(part));
        }
    }

    // If the selected part was destroyed, selects the next living one
    private void selectLivingPart() {
        if (!chimera.isAlive(selected) && !chimera.isDefeated()) {
            selected = chimera.firstAlive();
            events.monsterChanged(getMonster());
        }
    }

    private void checkTurn(boolean forPlayer) {
        if (isOver()) {
            throw new IllegalStateException("The battle is over");
        }
        if (playerTurn != forPlayer) {
            throw new IllegalStateException(forPlayer ? "It's the Chimera's turn" : "It's the player's turn");
        }
    }

    // BR-5: checked after every hit
    private void checkEnd() {
        if (isOver()) {
            return;
        }
        if (chimera.isDefeated()) {
            endBattle(BattleResult.VICTORY);
        } else if (!player.isAlive()) {
            endBattle(glitchedPart != null ? BattleResult.GLITCHED : BattleResult.DEFEAT);
        }
    }

    private void endBattle(BattleResult ending) {
        result = ending;
        events.battleEnded(ending);
    }
}