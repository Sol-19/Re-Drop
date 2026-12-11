package story;

import battle.encounters.Encounters;
import java.util.List;


/*
Summary:
Act 1 (the dungeon), in order: the slime's room, then the wolf's room. The lines are from the team's script.
Lines the player says during a fight aren't here, since they belong to the battle screen.
Omnis gives the first Code Block on its line. Each chest's quiz opens after the line that mentions it,
and the step after it reacts to what was inside.
 */
public class Act1 {
    private static final double START = 0.25; // where the player found Omnis in Act 0
    private static final double SLIME = 0.45;
    private static final double BEHIND = 0.33; // the slime sneaks up behind the player
    private static final double WOLF_ROOM_START = 0.1;
    private static final double WOLF = 0.7;
    private static final int OMNIS_CODE_BLOCKS = 3; // Omnis's gift before the Air Slime fight

    public static final StoryScene SLIME_ROOM = new StoryScene("Act 1: Slime Room", "dungeon-rubble", "dungeon", true, false, START, List.of(
        new StoryStep(START, "", null, List.of(
            new Line("Omnis", "HOHOHO, be grateful, kid. For I, Omnis will guide you."),
            new Line("Player", "But you're just a book, what can you do?"),
            new Line("Omnis", "This brat! I'm the book of knowledge, I know everything in this world, you can ask me anything!"),
            new Line("Player", "Uh huh... and if a monster showed up? Ano gagawin ko sa knowledge mo?"))),

        new StoryStep(SLIME, "", null, List.of(
            new Line("Omnis", "Ganyan na ba ang mga kabataan ngayon? So disrespectful. Speaking of monsters, there's one behind you."))),

        new StoryStep(SLIME, "AirSlime", Encounters.AIR_SLIME, List.of(
            new Line("Player", "Ano?! *screams* AHHH, ANO 'YAN?!"),
            new Line("Omnis", "Air slime. It's weak against sharp objects, but its Fortify makes it tough. Check your inventory, there should be a dagger there."),
            new Line("Player", "Found it! But what am I supposed to do? Ang tigas n'ya, parang hindi tatalab 'tong dagger."),
            new Line("Omnis", "Tsk tsk... this kid is so clueless. Hey, kid, here! Take this code block...", OMNIS_CODE_BLOCKS),
            new Line("Player", "Huh? What's this for?"),
            new Line("Omnis", "Figure it out... this is what you get for being so disrespectful."),
            new Line("Player", "What? Hey!!!"))).withSpriteAt(BEHIND).fadingIn(),

        new StoryStep(SLIME, "CHEST", null, Chests.SLIME, List.of(
            new Line("Player", "YESS! Napatay ko s'ya! Kita mo ba 'yon, you old book!"),
            new Line("Omnis", "Seems like you haven't learned your lesson yet. Whatever, take a look at the chest that the slime dropped, it should help you with your journey."),
            new Line("Player", "Whatever... What?! A quiz... Ugh, I hate this..."))).withSpriteAt(BEHIND),

        new StoryStep(SLIME, "OPEN_CHEST", null, List.of( // after the quiz
            new Line("Player", "Earth hammer? And more codeblocks! Nice!"),
            new Line("Omnis", "Did you get some good stuff? Kung oo, bilisan mo na at lumabas na tayo dito, ang dilim dilim..."),
            new Line("Player", "Oo na, eto na..."))).withSpriteAt(BEHIND),

        new StoryStep(StoryStep.EXIT, "", null, List.of()) // walk to the exit
    ));

    public static final StoryScene WOLF_ROOM = new StoryScene("Act 1: Wolf Room", "dungeon-archway", "dungeon", true, false, WOLF_ROOM_START, List.of(
        new StoryStep(WOLF, "", null, List.of(
            new Line("Player", "Nakikita ko na 'yung exit!"))),

        new StoryStep(WOLF, "GaleWolf", Encounters.GALE_WOLF, List.of( // it shows up after the fade
            new Line("Player", "Hala! Why is there a wolf guarding the entrance?!"),
            new Line("Gale Wolf", "*ROARS*"),
            new Line("Omnis", "That's a Gale Wolf, Wind element. With its thick fur and hide, your normal dagger is completely useless against it."),
            new Line("Player", "Then, what am I supposed to do?!"),
            new Line("Omnis", "You got some codeblocks, right? Use it."),
            new Line("Player", "Right!"),
            new Line("Omnis", "Take a look at the entries I contain, there should be a hint on what to turn the wolf into. Some elements are extremely effective against other types."),
            new Line("Player", "Gamit ang earth hammer na nakuha ko, perfect for this match!"))).fadingIn(),

        new StoryStep(WOLF, "CHEST", null, Chests.WOLF, List.of(
            new Line("Player", "HIYAHH! YES! I defeated it. Time to get the loot from the chest!"),
            new Line("Player", "Great... another quiz..."))),

        new StoryStep(WOLF, "OPEN_CHEST", null, List.of( // after the quiz
            new Line("Player", "A water bow and some codeblocks..."),
            new Line("Omnis", "If you're done let's get out of here."))),

        new StoryStep(StoryStep.EXIT, "", null, List.of()) // walk to the exit
    ));
}
