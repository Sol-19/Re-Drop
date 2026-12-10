package story;

import battle.encounters.Encounters;
import java.util.List;

/*
Summary:
Act 2 (the forest), in order: meeting Elowen and the kid, the ghoul, then the golem.
The lines are from the team's script. Lines the MC and Elowen say during a fight
aren't here, since they belong to the battle screen.
 */
public class Act2 {
    private static final double START = 0.1;
    private static final double ELOWEN = 0.35;
    private static final double KID = 0.65;
    private static final double GHOUL = 0.6;
    private static final double GOLEM = 0.6;
    private static final double EARL = 0.8;
    private static final double EXIT = 0.9;

    public static final StoryScene FOREST = new StoryScene("Act 2: Forest", "FOREST BACKGROUND", "forest", "FOREST PATH", true, false, START, List.of(
        new StoryStep(ELOWEN, "ELOWEN", null, List.of(
            new Line("MC", "Nakalabas din! Where are we?"),
            new Line("Omnis", "I don't know, I'm not a map, am I?"),
            new Line("MC", "And you call yourself the book of knowledge..."),
            new Line("Female Guide", "Who's there? Who are you?!"),
            new Line("MC", "Relax! I just got out of that dungeon... I'm harmless! *stomach growls*"),
            new Line("Female Guide", "HAHA! What was that?!"),
            new Line("MC", "I can't help it, I haven't eaten since I got here."),
            new Line("Elowen", "Let me give you some food, I'm Elowen, I'm from the Kingdom of Eleves, Sylvara. How about you?"),
            new Line("MC", "I'm from the Philippines..."),
            new Line("Elowen", "Philippines? I haven't heard of that place before!"),
            new Line("MC", "I'm from another world, even I don't know how I got here."),
            new Line("Elowen", "Ah, so you're an otherworlder, I'm assuming you don't know your way around?"),
            new Line("MC", "Yeah..."),
            new Line("Elowen", "How about you come with me? I'm travelling to the kingdom of Valtoria, it's a pretty big kingdom, I'm pretty sure you can find everything you're looking for there!"),
            new Line("MC", "Thanks, as a token of appreciation I can give you this water bow that I found in the dungeon. Let's go!"))),

        new StoryStep(KID, "KID", null, List.of(
            new Line("Kid", "*crying*"),
            new Line("MC", "Bakit ka naiyak, bata?"),
            new Line("Kid", "My brother, he got lost in the forest while foraging... Please help my brother..."),
            new Line("Elowen", "Don't worry, kid. We're gonna find your brother."),
            new Line("MC", "That's right."),
            new Line("Kid", "Really? Thank you! I last saw him over there!"),
            new Line("MC", "Let's go..."))),

        new StoryStep(EXIT, "", null, List.of()) // walk to the exit
    ));

    public static final StoryScene GHOUL_PATH = new StoryScene("Act 2: Ghoul", "FOREST BACKGROUND", "forest", "FOREST PATH", true, false, START, List.of(
        new StoryStep(GHOUL, "GHOUL", Encounters.E3, List.of(
            new Line("Elowen", "A ghoul! Get behind me, kid."),
            new Line("MC", "Tsk, another enemy, let me use my earth hammer..."),
            new Line("Omnis", "That's a ghoul, it is strong against blunt weapons because of its armor. But using your code blocks, you can change its attributes to match the weapons you got earlier."))),

        new StoryStep(GHOUL, "CHEST", null, Chests.GHOUL, List.of(
            new Line("Elowen", "I got it!... I killed it!"),
            new Line("MC", "Let's open the chest... of course a quiz again..."),
            new Line("Elowen", "A windcharged gauntlet!"),
            new Line("MC", "And some codeblocks, nice! Let's move further so we can find her brother."))),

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