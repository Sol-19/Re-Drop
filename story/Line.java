package story;

/*
Summary:
One line of dialogue. Some lines also hand the player Code Blocks (like Omnis's gift);
the player gets them once, when the line is finished. Most lines give none.
 */
public record Line(String speaker, String text, int codeBlocks) {
    public Line {
        if (codeBlocks < 0) {
            throw new IllegalArgumentException("A line can't give negative Code Blocks");
        }
    }

    // A line that gives nothing, so the script doesn't need a 0 on every line
    public Line(String speaker, String text) {
        this(speaker, text, 0);
    }

    public boolean givesCodeBlocks() {
        return codeBlocks > 0;
    }
}
