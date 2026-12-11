package entities;

/*
Summary:
The three parts of the Chimera, in the order they attack. The label is shown to the player,
and the code name is used in the terminal's class name (ChimeraUpperBody).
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