package entities;

import abilities.Ability;
import java.util.List;

public class GlitchDecorator extends Monster {
    /*
    Summary:
    Wraps a monster to turn it into its glitched form (BR-25). It's still the same monster with
    the same abilities, but with overpowered HP and attack. The monster inside never changes.
     */
    private static final int HP = 99999;
    private static final int ATTACK = 9999;

    private final Monster monster;

    public GlitchDecorator(Monster monster) {
        super(monster.getVariant());
        this.monster = monster;
    }

    // ---- The same as the monster inside ----

    @Override
    public List<Ability> getAbilities() {
        return monster.getAbilities();
    }

    @Override
    public Ability getAbility(int slot) {
        return monster.getAbility(slot);
    }

    // ---- Overpowered ----

    @Override
    public int getMaxHealthPoints() {
        return HP;
    }

    @Override
    public int getHealthPoints() {
        return HP;
    }

    @Override
    public int getAttackPoints() {
        return ATTACK;
    }
}
