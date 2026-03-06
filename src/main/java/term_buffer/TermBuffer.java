package term_buffer;

import java.util.ArrayDeque;
import java.util.ArrayList;

enum CursorDirection {
    Up, Left, Down, Right
}

public class TermBuffer{
    int width = 80;
    int height = 24;
    int screen_size = 1;

    int cursor_col = 0;
    int cursor_line = 0;
    TermAttribute current_attr = new TermAttribute();

    void setAttribute(TermAttribute attr) {
        this.current_attr = attr;
    }
    TermAttribute getCurrentAttr() {
        return this.current_attr;
    }

    int getCursorLine() {
        return cursor_line;
    }
    
    int getCursorColumn(){
        return cursor_col;
    }

    void move(CursorDirection dir, int n) {
        int line = cursor_line;
        int col = cursor_col;

        switch (dir) {
            case Down:
                line += n;
                break;
            case Left:
                col -= n;
                break;
            case Right:
                col += n;
                break;
            case Up:
                line += n;
                break;
            default:
                break;
        }
        setCursorPos(line, col);
    }
    //confined to screen size;
    void setCursorPos(int line, int col) {
        if (line < 0) {
            line = 0;
        }
        if (line >= screen_size) {
            line = screen_size - 1;
        }
        if (col < 0) {
            col = 0;
        }
        if (col >= width) {
            col = width - 1;
        }
        this.cursor_col = col;
        this.cursor_line = line;
    }

    int max_scrollback_size = 1000;
    ArrayList<TermLine> lines = new ArrayList<>(height);
 
    TermBuffer(int width, int height, int scrollback) {
        this.width = width;
        this.height = height;
        this.max_scrollback_size = scrollback;
        this.lines.add(new TermLine());
    }

    //(0,0) is the top left corner of the screen therefore 
    //scrollback contents are at negative line addresses.
    TermChar getTermCharAt(int line, int column) {
        if (line > screen_size) {
            throw new IndexOutOfBoundsException("Attempted access after the last line");
        }
        int lineIndex = this.lines.size() - screen_size + line;
        if (lineIndex < 0) {
            throw new IndexOutOfBoundsException("Attempted access before scrollback start");
        }
        return lines.get(lineIndex).get(column);
    }

    char getCharAt(int line, int column) {
        return getTermCharAt(line, column).getVal();
    }

    TermAttribute getTermAttrAt(int line, int column) {
        return getTermCharAt(line, column).attr;
    }

    public String lineToString(int line_idx) {
        return this.lines.get(line_idx).toString();
    }

    public String screenRelativeLineToString(int line) {
        return lineToString(lines.size() - screen_size + line);
    }
    
    void clearScreen() {
        this.screen_size = 1;
        this.lines.add(new TermLine());
    }

    void clearAll() {
        this.screen_size = 1;
        this.lines.clear();
        this.lines.add(new TermLine());
    }

    /**
     * Extracts the text from the N newest lines (the screen). 
    */
    public String screenToString() {
        ArrayList<String> screen = new ArrayList<>(screen_size);
        int i = lines.size() - screen_size;
        if (i < 0) {
            i = 0;
        }
        for (; i < lines.size(); ++i) {

            screen.add(lines.get(i).toString());
        }
        return String.join("\n", screen);
    }

    @Override
    public String toString() { 
        ArrayList<String> screen = new ArrayList<>(lines.size());
        for (TermLine termLine : lines) {
            screen.add(termLine.toString());
        }
        return String.join("\n", screen);
    }

    // adds line at the bottom of screen. Preserves cursor position relative to text.
    void addLine() {
        screen_size += 1;
        lines.add(new TermLine());

        // push top line to scrollback if at end of screen;
        if (screen_size > height) {
            screen_size -= 1;
            cursor_line -= 1;
        }
    }

}
