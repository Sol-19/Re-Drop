package story;

import battle.encounters.Encounters;
import java.util.List;
import rewards.Chest;
import rewards.Reward;
import items.weapons.EarthHammer;
import quiz.Question;

/*
Summary:
Act 1 (the dungeon), in order: the slime's room, then the wolf's room. The lines are from the team's script.
Lines the MC says during a fight aren't here, since they belong to the battle screen.
 */
public class Act1 {
    private static final double START = 0.25; // where the MC found Omnis in Act 0
    private static final double SLIME = 0.45;
    private static final double EXIT = 0.85;
    private static final double WOLF_ROOM_START = 0.1;
    private static final double WOLF = 0.7;

    public static final StoryScene SLIME_ROOM = new StoryScene("Act 1: Slime Room", "SLIME ROOM BACKGROUND", "EXIT", true, false, START, List.of(
        new StoryStep(START, "", null, List.of(
            new Line("Omnis", "HOHOHO, be grateful, kid. For I, Omnis will guide you."),
            new Line("MC", "But you're just a book, what can you do?"),
            new Line("Omnis", "This brat! I'm the book of knowledge, I know everything in this world, you can ask me anything!"),
            new Line("MC", "Uh huh... and if a monster showed up? Ano gagawin ko sa knowledge mo?"))),

        new StoryStep(SLIME, "AIR SLIME", Encounters.E1, List.of(
            new Line("Omnis", "Ganyan na ba ang mga kabataan ngayon? So disrespectful. Speaking of monsters, there's one behind you."),
            new Line("MC", "Ano?! *screams* AHHH, ANO 'YAN?!"),
            new Line("Omnis", "Air slime, although not easy to reach, it is weak against sharp objects. Check your inventory, there should be a dagger there."),
            new Line("MC", "Found it! But what am I supposed to do? Nalipad s'ya, hindi ko s'ya maabot."),
            new Line("Omnis", "Tsk tsk... this kid is so clueless. Hey, kid, here! Take this code block..."),
            new Line("MC", "Huh? What's this for?"),
            new Line("Omnis", "Figure it out... this is what you get for being so disrespectful"),
            new Line("MC", "What? Hey!!!"))),

        new StoryStep(SLIME, "CHEST", null, List.of(
            new Line("MC", "YESS! Napatay ko s'ya! Kita mo ba 'yon, you old book!"),
            new Line("Omnis", "Seems like you haven't learned your lesson yet. Whatever, take a look at the chest that the slime dropped, it should help you with your journey."),
            new Line("MC", "Whatever... What?! A quiz... Ugh, I hate this..."),
            new Line("MC", "Earth hammer? And more codeblocks! Nice!"),
            new Line("Omnis", "Did you get some good stuff? Kung oo, bilisan mo na at lumabas na tayo dito, ang dilim dilim..."),
            new Line("MC", "Oo na, eto na..."))),

        new StoryStep(EXIT, "", null, List.of()) // walk to the exit
    ));

    public static final StoryScene WOLF_ROOM = new StoryScene("Act 1: Wolf Room", "WOLF ROOM BACKGROUND", "EXIT", true, false, WOLF_ROOM_START, List.of(
        new StoryStep(WOLF, "GREAT WOLF", Encounters.E2, List.of(
            new Line("MC", "Nakikita ko na 'yung exit! *WOAH!* Why is there a wolf guarding the entrance?!"),
            new Line("Great Wolf", "*ROARS*"),
            new Line("Omnis", "That's a great wolf, with its thick fur and hide, your dagger is completely useless against it."),
            new Line("MC", "Then, what am I supposed to do?!"),
            new Line("Omnis", "You got some codeblocks, right? Use it."),
            new Line("MC", "Right!"),
            new Line("Omnis", "Turning it into a tidal wolf would make it weak to earth elements..."),
            new Line("MC", "Making the earth hammer I got, perfect for this match!"))),

        new StoryStep(WOLF, "CHEST", null, List.of(
            new Line("MC", "HIYAHH! YES! I defeated it. Time to get the loot from the chest!"),
            new Line("MC", "Great... another quiz... a water bow and some codeblocks..."),
            new Line("Omnis", "If you're done let's get out of here.")))
    ));
}
