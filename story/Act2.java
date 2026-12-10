package story;

import battle.encounters.Encounters;
import java.util.List;

/*
Summary:
Act 2 (the forest), in order: meeting Elowen, the ghoul, then the golem.
The lines are from the team's script. Lines the MC and Elowen say during a fight
aren't here, since they belong to the battle screen.
 */
public class Act2 {
    private static final double START = 0.1;
    private static final double ELOWEN = 0.35;
    private static final double TALK = 0.45; // talks before a fight end here, so the player can still change weapons
    private static final double GHOUL = 0.6;
    private static final double GOLEM = 0.6;
    private static final double EARL = 0.8;
    private static final double EXIT = 0.9;

    public static final StoryScene FOREST = new StoryScene("Act 2: Forest", "FOREST BACKGROUND", "forest", "FOREST PATH", true, false, START, List.of(
        new StoryStep(ELOWEN, "ELOWEN", null, List.of(
            new Line("Player", "Nakalabas din! Where are we?"),
            new Line("Omnis", "I don't know, hindi ako mapa, 'no! Knowledge ang meron ako, hindi GPS."),
            new Line("Player", "And you call yourself the book of knowledge..."),
            new Line("Female Guide", "Who's there? Sino ka?!"),
            new Line("Player", "Relax! Kakalabas ko lang ng dungeon na 'yon... I'm harmless! *stomach growls*"),
            new Line("Female Guide", "HAHA! Ano 'yon?!"),
            new Line("Player", "I can't help it, wala pa akong kain since I got here."),
            new Line("Elowen", "Let me give you some food. I'm Elowen, from Sylvara, a kingdom of elves. Ikaw?"),
            new Line("Player", "Taga-Pilipinas ako..."),
            new Line("Elowen", "Philippines? Ngayon ko lang narinig 'yan!"),
            new Line("Player", "Galing ako sa ibang mundo. Even I don't know kung paano ako napunta dito."),
            new Line("Elowen", "Ah, otherworlder ka pala. I'm assuming hindi mo alam ang daan?"),
            new Line("Player", "Yeah..."),
            new Line("Elowen", "Sumama ka na lang sa akin! Papunta ako sa kingdom of Valtoria, malaki 'yon, I'm pretty sure makikita mo doon lahat ng hinahanap mo!"),
            new Line("Player", "Thanks! As a token of appreciation, tutulungan kita sa biyahe. Wala rin naman akong ibang mapupuntahan. Tara na!"))),

        new StoryStep(EXIT, "", null, List.of()) // walk to the exit
    ));

    public static final StoryScene GHOUL_PATH = new StoryScene("Act 2: Ghoul", "FOREST BACKGROUND", "forest", "FOREST PATH", true, false, START, List.of(
        new StoryStep(TALK, "GHOUL", null, List.of(
            new Line("", "*Bushes rustle*"),
            new Line("Elowen", "A ghoul! Get behind me."),
            new Line("Player", "Tsk, another enemy. Let me use my earth hammer..."),
            new Line("Omnis", "Wait lang! That's a Grave Ghoul, Earth element. Earth din ang hammer mo, so walang advantage laban sa armor niya. Tumingin ka sa entry ng Grave Ghoul para malaman kung anong p'wedeng i-edit sa kan'ya."),
            new Line("Player", "Okay, pag-iisipan ko what weapon to use!"))).withSpriteAt(GHOUL + StoryStep.SPRITE_GAP),

        new StoryStep(GHOUL, "GHOUL", Encounters.E3, List.of(
            new Line("Player", "Okay, ready na ako!"))),

        new StoryStep(GHOUL, "CHEST", null, Chests.GHOUL, List.of(
            new Line("Player", "It worked! I won!"),
            new Line("Elowen", "Ang galing mo!"),
            new Line("Player", "Let's open the chest... of course, quiz na naman..."))),

        new StoryStep(GHOUL, "CHEST", null, List.of( // after the quiz
            new Line("Elowen", "A windcharged gauntlet!"),
            new Line("Player", "And some codeblocks, nice! Tara, tumuloy na tayo."))),

        new StoryStep(EXIT, "", null, List.of())
    ));

    public static final StoryScene GOLEM_PATH = new StoryScene("Act 2: Golem", "FOREST BACKGROUND", "forest", "VALTORIA ROAD", true, false, START, List.of(
        new StoryStep(GOLEM, "GOLEM", Encounters.E4, List.of(
            new Line("Kid", "*loud scream*"),
            new Line("Elowen", "Over there!"),
            new Line("MC", "What the hell is that!"),
            new Line("Omnis", "That's a Golem, no weaknesses found. But it can be turned into an Earth Golem which is weak against wind elements."),
            new Line("MC", "Perfect time to use the wind gauntlet I got! Let me use the codeblocks!"))),

        new StoryStep(GOLEM, "CHEST", null, Chests.GOLEM, List.of(
            new Line("Elowen", "You did it! You killed the golem!"),
            new Line("MC", "Hahh... Right... Let me open the chest... I better get something good considering I almost died."),
            new Line("MC", "AHH! NO WEAPONS?! MALAS!"),
            new Line("Elowen", "It's okay, at least you got some codeblocks, let's go to Valtoria now."))),

        new StoryStep(EARL, "EARL", null, List.of(
            new Line("Kid", "Earl! I was worried about you!"),
            new Line("Earl", "Thank you for helping me and my sister, this is Misha. I did not mean to eavesdrop but I heard you guys are going to Valtoria, we can guide you there."),
            new Line("Elowen", "Really?"),
            new Line("Earl", "Yes, me and my sister are both from Valtoria, consider it as a repayment for saving me."),
            new Line("Elowen", "Thank you, let's go!"),
            new Line("MC", "Yeah..."))),

        new StoryStep(EXIT, "", null, List.of())
    ));
}