package story;

/*
Summary:
Something that happens on screen when a line of dialogue starts, like the Chimera throwing the player back.
Most lines have NONE. distance is how far a throw sends someone back, as part of the screen's width.
 */
public enum StoryEffect {
    NONE(0),
    PLAYER_THROWN(0.15),  // the Chimera's projectile hits the player, and she flies back and lands lying down
    ELOWEN_THROWN(0.1),   // the same, for Elowen
    PLAYER_GETS_UP(0),
    ELOWEN_GETS_UP(0);

    private final double distance;

    StoryEffect(double distance) {
        this.distance = distance;
    }

    public double getDistance() {
        return distance;
    }
}
