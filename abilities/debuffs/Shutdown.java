package abilities.debuffs;

public class Shutdown implements Debuff {
    @Override
    public String description() { return "Dies when its HP drops below 10%"; }
}
