package tests.variants;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import variants.Element;

class ElementTest {
    @Test
    void windIsWeakToFire() {
        assertTrue(Element.WIND.isWeakTo(Element.FIRE));
    }

    @Test
    void earthIsWeakToWind() {
        assertTrue(Element.EARTH.isWeakTo(Element.WIND));
    }

    @Test
    void fireIsWeakToWater() {
        assertTrue(Element.FIRE.isWeakTo(Element.WATER));
    }

    @Test
    void waterIsWeakToEarth() {
        assertTrue(Element.WATER.isWeakTo(Element.EARTH));
    }

    @Test
    void windResistsEarth() {
        assertTrue(Element.WIND.resists(Element.EARTH));
    }

    @Test
    void earthResistsWater() {
        assertTrue(Element.EARTH.resists(Element.WATER));
    }

    @Test
    void fireResistsWind() {
        assertTrue(Element.FIRE.resists(Element.WIND));
    }

    @Test
    void waterResistsFire() {
        assertTrue(Element.WATER.resists(Element.FIRE));
    }
}
