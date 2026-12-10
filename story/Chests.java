package story;

import items.weapons.EarthHammer;
import items.weapons.WaterBow;
import items.weapons.WindGauntlet;
import java.util.List;
import quiz.Question;
import rewards.Chest;
import rewards.Reward;

/*
Summary:
Every chest of the story, with its question and its reward, in one place.
The acts only point at these constants, so the questions and the rewards
are changed here and nowhere else. The questions are placeholders: replace them.
Each chest asks one multiple-choice Question: (prompt, choices, index of the right choice, starting at 0).
The chest says the prompt one row at a time, so start a new row for each line of dialogue.
 */
//QUESTIONS ARE STILL PLACEHOLDERS, REPLACE THEM WITH REAL ONES. LATERRR
public final class Chests {
    // Slime room: Earth Hammer + 3 Code Blocks
        public static final Chest SLIME = new Chest(
                new Question("""
                        The chest hums, and an old voice speaks:
                        "A great wyrm sired a hatchling."
                        "The hatchling is born with its father's scales and its father's fire, and it learns no new trick the father did not already teach it."
                        "Yet it may also breathe frost, which its father never could."
                        "By what law does the blood of the elder pass to the young?"
                        """,
                        List.of("Inheritance: the child receives what the parent has, then adds its own",
                                "Polymorphism: the child forgets its parent and becomes a new beast",
                                "Encapsulation: the child hides its blood from the world",
                                "Abstraction: the child is only a rumor of what the parent was"),
                        0),
                new Reward(new EarthHammer(), 3));

    // Wolf room: Water Bow + 2 Code Blocks
        public static final Chest WOLF = new Chest(
                new Question("""
                        The chest trembles, and a low voice speaks.
                        "A new beast is called from the void."
                        "Before it draws its first breath, a rite is spoken over it."
                        "The rite gives it its name, its strength, and its hunger."
                        "What is this rite, spoken once at the moment of birth?"
                        """,
                        List.of("Constructor: the rite that sets up a beast the moment it is born",
                                "Destructor: the rite that unmakes a beast when it falls",
                                "Loop: the rite that repeats until the beast is told to stop",
                                "Exception: the rite that warns when something has gone wrong"),
                        0),
                new Reward(new WaterBow(), 2));

        // Ghoul path: Wind Gauntlet + 3 Code Blocks (polymorphism)
        public static final Chest GHOUL = new Chest(
                new Question("""
                        The chest shudders, and a hollow voice speaks.
                        "A war-horn sounds, and one command rolls across the field: Strike!"
                        "The slime splashes, the wolf bites, the golem crushes."
                        "One word, spoken to all, yet each beast answers in its own way."
                        "What is this law of the many forms?"
                        """,
                        List.of("Inheritance: the child receives what the parent has, then adds its own",
                                "Encapsulation: the beast keeps its inner workings hidden from the world",
                                "Polymorphism: one command, a different result for each kind of beast",
                                "Abstraction: only the outline of a beast is shown, never its details"),
                        2),
                new Reward(new WindGauntlet(), 3));

        // Golem path: no weapon ("MALAS!"), 3 Code Blocks (encapsulation)
        public static final Chest GOLEM = new Chest(
                new Question("""
                        The chest groans, and the stones of the ancient hall tremble.
                        "Long ago, a sage bound a living star inside the golem's breast."
                        "He sealed it behind walls of rune-carved rock, so that no hand, mortal or divine, could seize it."
                        "The star burns unseen, and only the golem's own will may tend its flame."
                        "What is the ancient law that keeps the heart of a being veiled from the world?"
                        """,
                        List.of("Polymorphism: one command, a different result for each kind of beast",
                                "Inheritance: the child receives what the parent has, then adds its own",
                                "Abstraction: only the outline of a beast is shown, never its details",
                                "Encapsulation: the beast keeps its inner workings hidden from the world"),
                        3),
                new Reward(null, 3)); // keep whatever your Reward uses for "no weapon"

    private Chests() {
        // only holds data, never created
    }
}