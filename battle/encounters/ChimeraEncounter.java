package battle.encounters;

import battle.ChimeraBattle;
import entities.Chimera;
import entities.Player;

public final class ChimeraEncounter extends Encounter {
    /*
    Summary:
    The Chimera's fight: three part encounters (head, upper body, lower body) fought as one boss.
    createChimera() builds fresh parts every time, so a retry starts from a clean slate (BR-30).
    Each part is checked when its own MonsterEncounter is written.
     */
    private static final String MUSIC = "boss";

    private final MonsterEncounter head;
    private final MonsterEncounter upperBody;
    private final MonsterEncounter lowerBody;

    public ChimeraEncounter(String title, MonsterEncounter head, MonsterEncounter upperBody,
                            MonsterEncounter lowerBody) {
        super(title, MUSIC);
        if (head == null || upperBody == null || lowerBody == null) {
            throw new IllegalArgumentException("Bad encounter: the Chimera needs three parts");
        }
        this.head = head;
        this.upperBody = upperBody;
        this.lowerBody = lowerBody;
    }

    @Override
    public ChimeraBattle startFight(Player player) {
        return new ChimeraBattle(player, this);
    }

    public Chimera createChimera() {
        return new Chimera(head.createMonster(), upperBody.createMonster(), lowerBody.createMonster());
    }
}
