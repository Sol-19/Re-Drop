package story;

import battle.encounters.Encounters;
import java.util.List;

/*
Summary:
Act 2 (the forest), in order: meeting Elowen, the ghoul, then the golem.
The lines are from the team's script. Each fight is two steps: the talk, then the fight once
the player walks up to the monster, so she can change her weapon in between.
Each chest's quiz opens after the last line of its step, and the step after it reacts to what was inside.
 */
public class Act2 {
    private static final double START = 0.1;
    private static final double ELOWEN = 0.35;
    private static final double TALK = 0.45; // talks before a fight end here, so the player can still change weapons
    private static final double GHOUL_SPRITE = 0.8;
    private static final double GHOUL = GHOUL_SPRITE - StoryStep.SPRITE_GAP; // stops in front of it, like every other monster
    private static final double GOLEM = 0.6;

    public static final StoryScene FOREST = new StoryScene("Act 2: Forest", "forest-rock", "forest", true, false, START, List.of(
        new StoryStep(ELOWEN, "", null, List.of(
            new Line("Player", "Nakalabas din! Where are we?"),
            new Line("Omnis", "I don't know, hindi ako mapa, 'no! Knowledge ang meron ako, hindi GPS."),
            new Line("Player", "And you call yourself the book of knowledge..."))),

        new StoryStep(ELOWEN, "ELOWEN", null, List.of( // she shows up after the fade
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
            new Line("Player", "Thanks! As a token of appreciation, tutulungan kita sa biyahe. Wala rin naman akong ibang mapupuntahan. Tara na!"))).fadingIn(),

        new StoryStep(StoryStep.EXIT, "", null, List.of()) // walk to the exit
    )).withScenery(
        new Scenery("scenery/bush9_3", 0.22),
        new Scenery("scenery/bush1_3", 0.62),
        new Scenery("scenery/bush9_4", 0.8));

    public static final StoryScene GHOUL_PATH = new StoryScene("Act 2: Ghoul", "forest-tree", "forest", true, false, START, List.of(
        new StoryStep(TALK, "", null, List.of(
            new Line("", "*Bushes rustle*"))),

        new StoryStep(TALK, "GraveGhoul", null, List.of(
            new Line("Elowen", "A ghoul! Get behind me."),
            new Line("Player", "Tsk, another enemy. Let me use my earth hammer..."),
            new Line("Omnis", "Wait lang! That's a Grave Ghoul, Earth element. Earth din ang hammer mo, so walang advantage laban sa armor niya. Tumingin ka sa entry ng Grave Ghoul para malaman kung anong p'wedeng i-edit sa kan'ya."),
            new Line("Player", "Okay, pag-iisipan ko what weapon to use!"))).withSpriteAt(GHOUL_SPRITE).fadingIn(),

        new StoryStep(GHOUL, "GraveGhoul", Encounters.GRAVE_GHOUL, List.of(
            new Line("Player", "Okay, ready na ako!"))).withSpriteAt(GHOUL_SPRITE),

        new StoryStep(GHOUL, "CHEST", null, Chests.GHOUL, List.of(
            new Line("Player", "It worked! I won!"),
            new Line("Elowen", "Ang galing mo!"),
            new Line("Player", "Let's open the chest... of course, quiz na naman..."))).withSpriteAt(GHOUL_SPRITE),

        new StoryStep(GHOUL, "OPEN_CHEST", null, List.of( // after the quiz
            new Line("Elowen", "A windcharged gauntlet!"),
            new Line("Player", "And some codeblocks, nice! Tara, tumuloy na tayo."))).withSpriteAt(GHOUL_SPRITE),

        new StoryStep(StoryStep.EXIT, "", null, List.of())
    )).withElowen().withScenery(
        new Scenery("scenery/bush9_4", 0.2),
        new Scenery("scenery/bush1_4", 0.53),
        new Scenery("scenery/bush10_3", 0.67));

    public static final StoryScene GOLEM_PATH = new StoryScene("Act 2: Golem", "forest-log", "forest", true, false, START, List.of(
        new StoryStep(TALK, "", null, List.of(
            new Line("", "*Loud thuds*"),
            new Line("Player", "Ano 'yon? May nangyayari ata do'n!"))),

        new StoryStep(TALK, "StormGolem", null, List.of( // it shows up after the fade
            new Line("Elowen", "Over there!"),
            new Line("Player", "Ano 'yan?!"),
            new Line("Omnis", "That's a Storm Golem, Wind element. Wala sa mga weapon mo ang malakas laban sa Wind. You have to turn it into another variant."),
            new Line("Player", "Perfect, may mga codeblocks pa ako! I'll use it to edit!"),
            new Line("Omnis", "Matigas ang katawan niya, pero mabagal siyang umatake. If needed, tanggalin mo ang mga ability niya."))).withSpriteAt(GOLEM + StoryStep.SPRITE_GAP).fadingIn(),

        new StoryStep(GOLEM, "StormGolem", Encounters.STORM_GOLEM, List.of(
            new Line("Player", "Here I go!"))),

        new StoryStep(GOLEM, "CHEST", null, Chests.GOLEM, List.of(
            new Line("Elowen", "You did it! Natalo mo ang golem!"),
            new Line("Player", "Hahh... Right... Let me open the chest... Sana maganda 'to, ang hirap ng laban na 'yon."))),

        new StoryStep(GOLEM, "OPEN_CHEST", null, List.of( // after the quiz
            new Line("Player", "AHH! NO WEAPONS?! MALAS!"),
            new Line("Elowen", "Okay lang 'yan, at least may codeblocks. Tara na sa Valtoria."),
            new Line("Player", "Yeah..."))),

        new StoryStep(StoryStep.EXIT, "", null, List.of())
    )).withElowen().withScenery(
        new Scenery("scenery/bush9_3", 0.25),
        new Scenery("scenery/bush10_4", 0.55),
        new Scenery("scenery/bush1_3", 0.78));
}
