package entities;

/*
Summary:
The three parts of the Chimera, in the order they attack (the Chimera's turn rotates
Head, then Upper body, then Lower body). Each part is its own Monster, so each keeps
its own variant, HP and abilities. The label is how the part is shown to the player.
 */
public enum ChimeraPart {
    HEAD("Head"),
    UPPER_BODY("Upper body"),
    LOWER_BODY("Lower body");

    private final String label;

    ChimeraPart(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}