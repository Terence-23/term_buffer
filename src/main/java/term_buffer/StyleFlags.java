package term_buffer;

/** 
 * Style flags for a terminal character supports any combination of bold, italic and underlined. 
*/
public class StyleFlags {
    public static final int ITALIC_MASK = 0x1;
    public static final int BOLD_MASK = 0x2;
    public static final int UNDERLINE_MASK = 0x4;

    int flags;

    public StyleFlags(int flags) {
        this.setFlags(flags);
    }

    public StyleFlags(boolean italic, boolean bold, boolean underline) {
        this.setFlags(italic, bold, underline);
    }

    public boolean isBold() {
        return (flags & BOLD_MASK) != 0;
    }

    public boolean isItalic() {
        return (flags & ITALIC_MASK) != 0;
    }

    public boolean isUnderline() {
        return (flags & UNDERLINE_MASK) != 0;
    }

    /**
     * Sets the flags to match boolean parameters.
     */
    public void setFlags(boolean italic, boolean bold, boolean underline) {
        int flags = 0;
        if (italic) {
            flags |= ITALIC_MASK;
        }
        if (bold) {
            flags |= BOLD_MASK;
        }
        if (underline) {
            flags |= UNDERLINE_MASK;
        }
        this.setFlags(flags);
    }

    public void setFlags(int flags) {
        this.flags = flags;
    }

}
