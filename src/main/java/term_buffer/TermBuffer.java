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
    
    int max_scrollback_size = 1000;
    ArrayList<TermLine> lines = new ArrayList<>(height);

    public void setAttribute(TermAttribute attr) {
        this.current_attr = attr;
    }

    public TermAttribute getCurrentAttr() {
        return this.current_attr;
    }

    public int getCursorLine() {
        return cursor_line;
    }
    
    public int getCursorColumn(){
        return cursor_col;
    }

    public void moveCursor(CursorDirection dir, int n) {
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
    public void setCursorPos(int line, int col) {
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

 
    public TermBuffer(int width, int height, int scrollback) {
        this.width = width;
        this.height = height;
        this.max_scrollback_size = scrollback;
        this.lines.add(new TermLine());
    }

    //(0,0) is the top left corner of the screen therefore 
    //scrollback contents are at negative line addresses.
    public TermChar getTermCharAt(int line, int column) {
        if (line > screen_size) {
            throw new IndexOutOfBoundsException("Attempted access after the last line");
        }
        int lineIndex = this.lines.size() - screen_size + line;
        if (lineIndex < 0) {
            throw new IndexOutOfBoundsException("Attempted access before scrollback start");
        }
        return lines.get(lineIndex).get(column);
    }

    public char getCharAt(int line, int column) {
        return getTermCharAt(line, column).getVal();
    }

    public TermAttribute getTermAttrAt(int line, int column) {
        return getTermCharAt(line, column).attr;
    }

    public String lineToString(int line_idx) {
        return this.lines.get(line_idx).toString();
    }

    public String screenRelativeLineToString(int line) {
        return lineToString(lines.size() - screen_size + line);
    }
    
    public void clearScreen() {
        this.screen_size = 1;
        this.lines.add(new TermLine());
    }

    public void clearAll() {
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

    //Screen + scrollback
    @Override
    public String toString() { 
        ArrayList<String> screen = new ArrayList<>(lines.size());
        for (TermLine termLine : lines) {
            screen.add(termLine.toString());
        }
        return String.join("\n", screen);
    }

    // adds line at the bottom of screen. Preserves cursor position relative to text.
    public void addLine() {
        screen_size += 1;
        lines.add(new TermLine());

        // push top line to scrollback if at end of screen;
        if (screen_size > height) {
            screen_size -= 1;
            cursor_line -= 1;
        }
    }
    
    void handleLineOverflow(ArrayList<TermChar> overflow){

        if (overflow.isEmpty()) { 
            return; 
        }
        //divide overflow into lines
        ArrayList<TermLine> overflow_lines = new ArrayList<>((overflow.size()) / width + 1);
        for (int i = 0; i < overflow.size(); i += width) {
            //divide overflow into chunks of size width. 
            overflow_lines.add(
                new TermLine(overflow.subList(i, Math.min(i + width, overflow.size())))
            );
        }
        //insert overflowing lines into buffer
        for (TermLine l : overflow_lines) {
            cursor_line++;
            lines.add(lines.size() - screen_size + cursor_line, l);
            if (screen_size > height) {
                cursor_line--;
                screen_size--;
            }
        }
        //remove lines past scrollback size
        int num_lines_to_remove = lines.size() - max_scrollback_size - screen_size;

        while (num_lines_to_remove > 0) {
            num_lines_to_remove--;
            lines.remove(num_lines_to_remove);
        }
        //move cursor to the end of last inserted line
        cursor_col = overflow_lines.getLast().size();
    }

    public void writeText(String text) {
        TermLine current_line = lines.get(lines.size() - screen_size + cursor_line);
        ArrayList<TermChar> overflow = current_line.overwriteWithOverflow(
                new TermLine(text, current_attr), 
                width, 
                cursor_col
        );
        if (overflow.isEmpty()) {
            cursor_col += text.length();
            return;
        }
        handleLineOverflow(overflow);

    }
    public void insertText(String text){

        TermLine current_line = lines.get(lines.size() - screen_size + cursor_line);
        ArrayList<TermChar> overflow = current_line.insertWithOverflow(
                new TermLine(text, current_attr), 
                width,
                cursor_col
                );

        if (overflow.isEmpty()) {
            cursor_col += text.length();
            return;
        }
        handleLineOverflow(overflow);
    }

}
