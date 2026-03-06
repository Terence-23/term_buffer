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
        this.attr = new TermAttribute();
    }

    TermChar(char val) {
        this.val = val;
        this.isEmpty = false;
        this.attr = new TermAttribute();
    }
    TermChar(char val, TermAttribute attr) {
        this.val = val;
        this.isEmpty = false;
        this.attr = attr;
    }

    TermChar(TermAttribute attr) {
        this.attr = attr;
        this.isEmpty = true;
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

    public TermAttribute attr;
} 
 
