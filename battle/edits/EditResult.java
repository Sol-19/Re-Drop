package battle.edits;

public enum EditResult {
    /*
    Summary:
    What happened to one edit in battle (BR-21 to BR-25).
    APPLIED:  done; it cost 1 Code Block and the player's turn
    REFUSED:  a harmless mistake (a wrong slot, a duplicate); free, still the player's turn
    WARNED:   the first wrong edit of the battle; not applied, free, still the player's turn
    GLITCHED: the second wrong edit; the monster glitched, and its next hit loses the battle
     */
    APPLIED,
    REFUSED,
    WARNED,
    GLITCHED
}
