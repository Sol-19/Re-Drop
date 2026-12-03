package variants;

public enum Element {
    /*
    Summary:
    The four elements. Every element has exactly one weakness:
    WIND is weak to FIRE, EARTH to WIND, FIRE to WATER, WATER to EARTH.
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
}
