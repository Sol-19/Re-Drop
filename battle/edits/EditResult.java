package battle.edits;

public enum EditResult {
    /*
    Summary:
    What happened to one edit in battle (BR-21 to BR-25).
    APPLIED:  done; it cost 1 Code Block, still the player's turn
    REFUSED:  a harmless mistake (a wrong slot, a duplicate); free, still the player's turn
    WARNED:   a wrong edit; not applied, free, still the player's turn
    GLITCHED: a wrong edit after a warning; the monster glitched, and its next hit loses the battle
     */
    APPLIED,
    REFUSED,
    WARNED,
    GLITCHED
}
