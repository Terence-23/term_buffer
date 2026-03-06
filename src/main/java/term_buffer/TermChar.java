package term_buffer;


/**
 * A terminal character store. Supports colors and styles.
 */
public class TermChar {

    //assume all characters are in unicode or -1 to signify emtpy character;

    char val;
    boolean isEmpty;

    TermChar(){
        this.isEmpty = true;
    }

    TermChar(char val) {
        this.val = val;
        this.isEmpty = false;
    }
    
    boolean isEmpty() {
        return isEmpty;
    }
    
    char getVal() {
        if (isEmpty) {
            throw new RuntimeException("Empty chars have undefined value");
        }
        return val;
    }

    void setVal(char val) {
        isEmpty = false;
        this.val = val;
    }

    TermColor foreground;
    TermColor background;
    StyleFlags flags;
} 
 
