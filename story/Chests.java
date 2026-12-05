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
 */
//QUESTIONS ARE STILL PLACEHOLDERS, REPLACE THEM WITH REAL ONES. LATERRR
public final class Chests {
    // Slime room: Earth Hammer + 3 Code Blocks
    public static final Chest SLIME = new Chest(
            new Question("Placeholder: which keyword makes a class inherit another?",
                    List.of("implements", "extends", "super", "static"), 1),
            new Reward(new EarthHammer(), 3));

    // Wolf room: Water Bow + 2 Code Blocks
    public static final Chest WOLF = new Chest(
            new Question("Placeholder: what does a constructor do?",
                    List.of("Deletes an object", "Sets up a new object", "Prints text", "Starts the JVM"), 1),
            new Reward(new WaterBow(), 2));

    // Ghoul path: Wind Gauntlet + 3 Code Blocks
    public static final Chest GHOUL = new Chest(
            new Question("Placeholder: what is polymorphism?",
                    List.of("Many classes in one file", "One call, different behaviour per type", "Copying a class", "A kind of loop"), 1),
            new Reward(new WindGauntlet(), 3));

    // Golem path: no weapon ("MALAS!"), 3 Code Blocks
    public static final Chest GOLEM = new Chest(
            new Question("Placeholder: what is thrown when you read index 5 of a 3-item array?",
                    List.of("NullPointerException", "ArrayIndexOutOfBoundsException", "IOException", "None"), 1),
            new Reward(null, 3));

    private Chests() {
        // only holds data, never created
    }
}