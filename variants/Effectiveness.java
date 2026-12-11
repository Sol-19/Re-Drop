package variants;

public enum Effectiveness {
    /*
    Summary:
    How well an attack's element does against a monster's element: a weakness doubles
    the damage and a resistance halves it. An attack with no element is always NEUTRAL.
     */
    SUPER_EFFECTIVE(2.0),
    NEUTRAL(1.0),
    NOT_VERY_EFFECTIVE(0.5);

    private final double multiplier;

    Effectiveness(double multiplier) {
        this.multiplier = multiplier;
    }

    public double getMultiplier() {
        return multiplier;
    }
}
