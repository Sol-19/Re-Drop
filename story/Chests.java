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
Every chest of the story, with its quiz and its reward, in one place.
The acts only point at these constants, so the questions and the rewards
are changed here and nowhere else. The questions are placeholders: replace them.
Each Question is (prompt, choices, index of the right choice, starting at 0).
A chest needs at least 1 question; 3 is the plan (only 2 mistakes are allowed).
 */
//QUESTIONS ARE STILL PLACEHOLDERS, REPLACE THEM WITH REAL ONES. LATERRR
public final class Chests {
    // Slime room: Earth Hammer + 3 Code Blocks
    public static final Chest SLIME = new Chest(List.of(
            new Question("Placeholder 1: which keyword makes a class inherit another?",
                    List.of("implements", "extends", "super", "static"), 1),
            new Question("Placeholder 2: what is an Ability[] in Java?",
                    List.of("A list that grows", "An array of fixed size", "A map", "A set"), 1),
            new Question("Placeholder 3: which one hides a field from other classes?",
                    List.of("public", "private", "final", "abstract"), 1)),
            new Reward(new EarthHammer(), 3));

    // Wolf room: Water Bow + 2 Code Blocks
    public static final Chest WOLF = new Chest(List.of(
            new Question("Placeholder 1: what does a constructor do?",
                    List.of("Deletes an object", "Sets up a new object", "Prints text", "Starts the JVM"), 1),
            new Question("Placeholder 2: which one cannot be instantiated?",
                    List.of("A record", "An abstract class", "An enum", "A final class"), 1),
            new Question("Placeholder 3: which loop checks its condition first?",
                    List.of("do-while", "while", "both", "neither"), 1)),
            new Reward(new WaterBow(), 2));

    // Ghoul path: Wind Gauntlet + 3 Code Blocks
    public static final Chest GHOUL = new Chest(List.of(
            new Question("Placeholder 1: what is polymorphism?",
                    List.of("Many classes in one file", "One call, different behaviour per type", "Copying a class", "A kind of loop"), 1),
            new Question("Placeholder 2: what does an interface hold?",
                    List.of("Only fields", "Methods a class must provide", "Only constants", "Nothing"), 1),
            new Question("Placeholder 3: what does 'static' mean on a method?",
                    List.of("It can't be called", "It belongs to the class, not an object", "It can't return", "It is private"), 1)),
            new Reward(new WindGauntlet(), 3));

    // Golem path: no weapon ("MALAS!"), 3 Code Blocks
    public static final Chest GOLEM = new Chest(List.of(
            new Question("Placeholder 1: what is thrown when you read index 5 of a 3-item array?",
                    List.of("NullPointerException", "ArrayIndexOutOfBoundsException", "IOException", "None"), 1),
            new Question("Placeholder 2: which collection keeps insertion order and allows duplicates?",
                    List.of("Set", "List", "Map", "Enum"), 1),
            new Question("Placeholder 3: what does 'final' on a variable mean?",
                    List.of("It can be changed", "It can be set only once", "It is deleted", "It is static"), 1)),
            new Reward(null, 3));

    private Chests() {
        // only holds data, never created
    }
}