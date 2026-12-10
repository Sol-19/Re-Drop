package story;

import battle.encounters.Encounters;
import java.util.List;

/*
Summary:
Act 3 (Valtoria), in order: arriving at the city, then the Chimera.
The lines are from the team's script. Lines the MC says during the fight
aren't here, since they belong to the battle screen.

The Chimera's fight is Encounters.E5: three parts fought as one boss (see ChimeraBattle).
 */
public class Act3 {
    private static final double START = 0.1;
    private static final double CHIMERA = 0.65;
    private static final double EXIT = 0.9;

    public static final StoryScene VALTORIA = new StoryScene("Act 3: Valtoria", "VALTORIA BACKGROUND", "valtoria", "END", true, false, START, List.of(
        new StoryStep(START, "", null, List.of(
            new Line("Earl", "We're here..."),
            new Line("Misha", "Earl, what's happening?"),
            new Line("Earl", "I don't know, let's go check it out."),
            new Line("Elowen", "Let's follow them!"),
            new Line("MC", "Okay..."))),

        new StoryStep(CHIMERA, "CHIMERA", Encounters.E5, List.of(
            new Line("Elowen", "Is that a..."),
            new Line("Omnis", "Chimera, no weaknesses, extremely powerful, and on par with some of the strongest armies in strength."),
            new Line("Elowen", "Why is it here..."),
            new Line("MC", "Kids, be careful!"),
            new Line("MC", "Omnis, let me edit the chime-"),
            new Line("Elowen", "NO!"),
            new Line("MC", "Elowen!"),
            new Line("MC", "Earl! Misha!"),
            new Line("MC", "OMNISSSSS! Get ready to kill that monster."),
            new Line("Omnis", "This kid... Looks like you had some balls after all."))),

        new StoryStep(CHIMERA, "", null, List.of(
            new Line("MC", "HAHHH... HAHH... gg puga ez..."),
            new Line("Earl", "Are you okay?"),
            new Line("Knights", "Help them! Evacuate the citizens!"),
            new Line("Elowen", "What happened? Did you defeat the chimera? How?"),
            new Line("MC", "*stomach growls* I'm hungry..."),
            new Line("Elowen", "Of course you are..."),
            new Line("MC", "*faints* ... To be continued..."))),

        new StoryStep(EXIT, "", null, List.of())
    ));
}