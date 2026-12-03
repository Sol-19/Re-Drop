package variants;

public enum Element {
    /*
    Summary:
    The four elements. Every element has exactly one weakness:
    WIND is weak to FIRE, EARTH to WIND, FIRE to WATER, WATER to EARTH.
    Resistance is the same cycle run backwards: WIND resists EARTH, EARTH resists WATER,
    FIRE resists WIND, WATER resists FIRE.
     */
    FIRE,
    WATER,
    EARTH,
    WIND;

    // True if an attack of that element hits this element's weakness, e.g. WIND.isWeakTo(FIRE)
    public boolean isWeakTo(Element attack) {
        return switch (this) {
            case WIND -> attack == FIRE;
            case EARTH -> attack == WIND;
            case FIRE -> attack == WATER;
            case WATER -> attack == EARTH;
        };
    }

    // True if an attack of that element is not very effective, e.g. WIND.resists(EARTH):
    // the attack's element is itself weak to this one
    public boolean resists(Element attack) {
        return attack.isWeakTo(this);
    }

    // How well an attack of that element does against this element, e.g. WIND.effectivenessAgainst(FIRE)
    // is SUPER_EFFECTIVE. The multiplier itself lives in Effectiveness.
    public Effectiveness effectivenessAgainst(Element attack) {
        if (isWeakTo(attack)) {
            return Effectiveness.SUPER_EFFECTIVE;
        }
        if (resists(attack)) {
            return Effectiveness.NOT_VERY_EFFECTIVE;
        }
        return Effectiveness.NEUTRAL;
    }
}
