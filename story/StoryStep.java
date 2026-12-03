
package story;

import java.util.List;

/*
Summary:
One part of the story. It starts when the MC reaches x (a part of the screen's width,
so 0.5 is the middle). The sprite is what stands in front of the MC, or "" for nothing.
With no lines, it ends as soon as the MC gets there. If endsInFight is true, a battle starts after the last line.
 */
public record StoryStep(double x, String sprite, boolean endsInFight, List<Line> lines) {
}
