package entities;

/*
Summary:
The three parts of the Chimera, in the order they attack (the Chimera's turn rotates
Head, then Upper body, then Lower body). Each part is its own Monster, so each keeps
its own variant, HP and abilities. The label is how the part is shown to the player,
and the code name is how the terminal writes it in a class name (ChimeraUpperBody).
 */
public enum ChimeraPart {
    HEAD("Head", "Head"),
    UPPER_BODY("Upper body", "UpperBody"),
    LOWER_BODY("Lower body", "LowerBody");

    private final String label;
    private final String codeName;

    ChimeraPart(String label, String codeName) {
        this.label = label;
        this.codeName = codeName;
    }

    public String getLabel() {
        return label;
    }

    public String getCodeName() {
        return codeName;
    }
}