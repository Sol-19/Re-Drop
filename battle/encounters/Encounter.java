package battle.encounters;

import battle.Fight;
import entities.Player;

public abstract class Encounter {
    /*
    Summary:
    A scripted fight (battle-rules §9): its title, the music that plays during it, and which
    kind of Fight it starts. A MonsterEncounter is a fight against one monster, and a
    ChimeraEncounter is the Chimera's three parts fought as one boss.

    startFight() is how the game begins a fight, so nothing outside asks which kind
    of encounter it has. The story's fights are in Encounters.
     */
    private final String title;
    private final String music;

    protected Encounter(String title, String music) {
        if (title == null || music == null) {
            throw new IllegalArgumentException("Bad encounter: the title and music can't be null");
        }
        this.title = title;
        this.music = music;
    }

    public String getTitle() {
        return title;
    }

    public String getMusic() {
        return music;
    }

    // A new fight against this encounter, with the player's equipped weapon
    public abstract Fight startFight(Player player);
}
