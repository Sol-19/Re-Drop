package story;

/*
Summary:
One line of dialogue. Some lines also hand the player Code Blocks (like Omnis's gift);
the player gets them once, when the line is finished. Most lines give none.
A line can also start an effect on screen (see StoryEffect); most have NONE.
 */
public record Line(String speaker, String text, int codeBlocks, StoryEffect effect) {
    public Line {
        if (codeBlocks < 0) {
            throw new IllegalArgumentException("A line can't give negative Code Blocks");
        }
    }

    // A line that gives nothing, so the script doesn't need a 0 on every line
    public Line(String speaker, String text) {
        this(speaker, text, 0, StoryEffect.NONE);
    }

    public Line(String speaker, String text, int codeBlocks) {
        this(speaker, text, codeBlocks, StoryEffect.NONE);
    }

    public Line(String speaker, String text, StoryEffect effect) {
        this(speaker, text, 0, effect);
    }

    public boolean givesCodeBlocks() {
        return codeBlocks > 0;
    }
}
