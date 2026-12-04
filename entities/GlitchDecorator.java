package entities;

import abilities.Ability;
import java.util.List;
import variants.Variant;

public class GlitchDecorator extends Monster {
    /*
    Summary:
    Wraps a monster to turn it into its glitched form (BR-25). It has its own overpowered HP and attack.
    Everything else, like the variant and the abilities, still comes from the monster inside.
     */
    private static final int HP = 99999;
    private static final int ATTACK = 9999;

    private final Monster monster;

    public GlitchDecorator(Monster monster) {
        super(monster.getVariant());
        this.monster = monster;
        setMaxHealthPoints(HP); // it starts at full HP
        setAttackPoints(ATTACK);
    }

    @Override
    public boolean isGlitched() {
        return true;
    }

    // ---- The monster inside answers the rest ----

    @Override
    public Variant getVariant() {
        return monster.getVariant();
    }

    @Override
    public void setVariant(Variant variant) {
        monster.setVariant(variant);
    }

    @Override
    public List<Ability> getAbilities() {
        return monster.getAbilities();
    }

    @Override
    public Ability getAbility(int slot) {
        return monster.getAbility(slot);
    }

    @Override
    public void addAbility(int slot, String name) {
        monster.addAbility(slot, name);
    }

    @Override
    public void changeAbility(int slot, String newName) {
        monster.changeAbility(slot, newName);
    }

    @Override
    public void removeAbility(int slot) {
        monster.removeAbility(slot);
    }
}
