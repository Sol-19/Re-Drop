package battle.encounters;

import battle.Fight;
import entities.Player;

public abstract class Encounter {
    /*
    Summary:
    A scripted fight: its title, its music, and which kind of Fight it starts.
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
