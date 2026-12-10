package story;

import java.util.List;

/*
Summary:
Act 0: the player rushes to Colsec, slips on the stairs and wakes up in a dungeon.
The lines are from the team's script.
 */
public class Act0 {
    private static final double START = 0.1;
    private static final double STAIRS = 0.88; // the middle of the stairs in cas.png
    private static final double BOOK = 0.25;

    public static final StoryScene CAS = new StoryScene("Act 0: CAS", "cas", "menu", false, false, false, START, List.of(
        new StoryStep(START, "", null, List.of(
            new Line("Player", "Hala! anong oras na pala. I was so occupied with doing my assignments that I forgot the office hours ng Colsec. I better hurry up, baka mamaya hindi ko pa madrop 'tong Math 54 na 'to!"))),

        new StoryStep(0.4, "", null, List.of(
            new Line("Player", "Bilis bilis bilis..."))),

        new StoryStep(STAIRS, "", null, List.of(
            new Line("Player", "Woah woah!!!!")))
    ));

    public static final StoryScene DUNGEON = new StoryScene("Act 0: Dungeon", "dungeon-rubble", "dungeon", false, true, START, List.of(
        new StoryStep(START, "ENCYCLOPEDIA", null, List.of(
            new Line("Player", "*grunts* Nasan ako? I remember slipping sa stairs nung pababa na ako ng Colsec... What the hell happened? This looks like a cave, so dark and nakakatakot!")))
            .withSpriteAt(BOOK + StoryStep.SPRITE_GAP),

        new StoryStep(BOOK, "ENCYCLOPEDIA", null, List.of(
            new Line("Player", "Huh? Ano 'to? Why is there an Encyclopedia here..."),
            new Line("Encyclopedia", "Hoho... hey! Watch your hands, kid!"),
            new Line("Player", "HALA! Bakit nagsasalita 'to? Am I dreaming?!"),
            new Line("Omnis", "Hindi ka nananaginip... Ehem... Welcome to Morvaine... I'm the book of knowledge, Omnis. Morvaine is a world full of wonders and magic, and of course, monsters."),
            new Line("Player", "Monsters?! Magic?! Estudyante lang ako! How am I supposed to survive here?!")))
    ));
}
