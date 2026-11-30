package abilities.buffs;

public class Restore implements Buff {
    @Override
    public String description() { return "Once, recovers full HP when its HP drops below 30%"; }
}
