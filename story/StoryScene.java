package story;

import java.util.List;

/*
Summary:
One place in the story and what happens there, in order. The next scene starts
after the last step. The exit is what stands at the right side of the screen.
 */
public record StoryScene(String name, String background, String exit, boolean hasOmnis,
                         double startX, List<StoryStep> steps) {
}
