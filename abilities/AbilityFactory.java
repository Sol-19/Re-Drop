package abilities;

import abilities.buffs.*;
import abilities.debuffs.*;
import exceptions.InvalidEditException;

public class AbilityFactory {
    // Creates a new ability from its exact class name
    public static Ability create(String name) {
        if (name == null) {
            throw new InvalidEditException("cannot find symbol: null");
        }
        return switch (name) {
            case "Regeneration" -> new Regeneration();
            case "Guard" -> new Guard();
            case "Empower" -> new Empower();
            case "Weaken" -> new Weaken();
            case "Reflect" -> new Reflect();
            case "Revive" -> new Revive();
            case "Counter" -> new Counter();
            case "DoubleStrike" -> new DoubleStrike();
            case "Restore" -> new Restore();
            case "Endure" -> new Endure();
            case "LowPower" -> new LowPower();
            case "Vulnerable" -> new Vulnerable();
            case "ReducedHealth" -> new ReducedHealth();
            case "Decay" -> new Decay();
            case "LowAccuracy" -> new LowAccuracy();
            case "Slow" -> new Slow();
            case "LifeGift" -> new LifeGift();
            case "HealBlock" -> new HealBlock();
            case "Shutdown" -> new Shutdown();
            case "Recoil" -> new Recoil();
            default -> throw new InvalidEditException("cannot find symbol: " + name);
        };
    }
}