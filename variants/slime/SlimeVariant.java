package variants.slime;
import variants.Element;
import variants.Species;
import variants.Variant;

public abstract class SlimeVariant extends Variant {
    // Every Slime variant passes Species.SLIME, so no slime can get it wrong.
    protected SlimeVariant(Element element, int baseHp, int baseAttack) {
        super(Species.SLIME, element, baseHp, baseAttack);
    }
}


//used slime as base strength 
//1x for slime
//1.5x for ghoul
//2x for wolf
//2.5x for golem
//VARIANTS HAVE
//EARTH HIGHEST HP LOWEST ATK
//FIR AVERAGE HP HIGH ATK
//WATER HIGH HP AVERAGE ATK
//WIND LOWEST HP HIGHEST ATK
