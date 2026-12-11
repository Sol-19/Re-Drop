package story;

import battle.encounters.Encounters;
import java.util.List;

/*
Summary:
Act 3 (Valtoria), in order: arriving at the park, then the Chimera in front of the cathedral.
The lines are from the team's script. The fight starts once the player walks up to the Chimera
after the talk, so she can change her weapon in between. A line with no speaker tells what happens.
In front of the cathedral, the Chimera throws the player and Elowen back (StoryEffect). The player gets up
at "Elowen!", and Elowen stays down until she wakes up after the fight.

The Chimera's fight is Encounters.CHIMERA: three parts fought as one boss (see ChimeraBattle).
 */
public class Act3 {
    private static final double START = 0.1;
    private static final double TALK = 0.5; // the talk ends here, so the player can still change weapons
    private static final double CHIMERA = 0.6; // where the player stops, in front of it
    private static final double CHIMERA_SPRITE = 0.75;
    private static final int OMNIS_CODE_BLOCKS = 10; // Omnis's gift before the Chimera fight

    public static final StoryScene PARK = new StoryScene("Act 3: Valtoria", "valtoria-park", "valtoria", true, false, START, List.of(
        new StoryStep(START, "", null, List.of(
            new Line("Elowen", "We're here..."),
            new Line("", "*Distant screams*"),
            new Line("Elowen", "Let's go over there!"),
            new Line("Player", "Okay..."))),

        new StoryStep(StoryStep.EXIT, "", null, List.of()) // walk to where the screams are
    )).withElowen();

    public static final StoryScene CATHEDRAL = new StoryScene("Act 3: Cathedral", "valtoria-cathedral", "valtoria", true, false, START, List.of(
        new StoryStep(TALK, "Chimera", null, List.of(
            new Line("Elowen", "Is that a..."),
            new Line("Omnis", "That's a Chimera. No single weakness, kasi each part has a different element."),
            new Line("Elowen", "Why is it here..."),
            new Line("", "*You strike with the Wind Gauntlet. The Chimera is furious!*"),
            new Line("Player", "Omnis, let me edit the chime-"),
            new Line("", "*Its paw slaps you into a wall!*", StoryEffect.PLAYER_THROWN),
            new Line("Elowen", "NO!"),
            new Line("", "*Its tail knocks Elowen down. The Chimera raises its paw over her...*", StoryEffect.ELOWEN_THROWN),
            new Line("Player", "Elowen!", StoryEffect.PLAYER_GETS_UP),
            new Line("", "*Something awakens in you. A blast of wind knocks the paw away!*"),
            new Line("Player", "OMNISSSSS! Get ready to kill that monster."),
            new Line("Omnis", "Isang weapon lang ang pwede mong gamitin sa laban na 'to, so pumili ka na ngayon. Bawat parte may sariling element at ability."))).withSpriteAt(CHIMERA_SPRITE),

        new StoryStep(CHIMERA, "Chimera", Encounters.CHIMERA, List.of(
            new Line("Omnis", "This kid... Looks like you had some balls after all. Here, take these code blocks!", OMNIS_CODE_BLOCKS))).withSpriteAt(CHIMERA_SPRITE),

        new StoryStep(CHIMERA, "", null, List.of(
            new Line("Player", "HAHHH... HAHH... gg puga ez..."))),

        new StoryStep(CHIMERA, "KNIGHT", null, List.of( // the knight shows up after the fade
            new Line("Knights", "Help them! I-evacuate ang mga citizen!"),
            new Line("Elowen", "*wakes up* What happened? Natalo mo ba ang chimera? Paano?", StoryEffect.ELOWEN_GETS_UP),
            new Line("Player", "*stomach growls* I'm hungry..."),
            new Line("Elowen", "Of course you are..."),
            new Line("Player", "*faints*"))).fadingIn() // the ending shows after this
    )).withElowen();
}