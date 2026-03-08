package term_buffer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BufferTest{

    void bufferInvariants(TermBuffer buf){

        //all lines are at most width big
        for (int i =0; i < buf.lines.size(); ++i) {
            if (buf.lines.get(i).size() > buf.width) {
                assertTrue(false);
            }
        }

        //there is at most max_scrollback_size + screen_size many lines
        assertTrue(buf.lines.size() <= buf.max_scrollback_size + buf.screen_size);
        //screen_size is not grerater than height
        assertTrue(buf.screen_size <= buf.height); 

        // cursor is on screen 
        assertTrue(buf.cursor_col >= 0);
        assertTrue(buf.cursor_col <= buf.width);
        assertTrue(buf.cursor_line >= 0);
        assertTrue(buf.cursor_line <= buf.screen_size);
        
    }

    //Setup
    @Test
    void setup_test() {

        TermBuffer buf = new TermBuffer(80, 24, 1000);

        bufferInvariants(buf);
        assertTrue(buf.width == 80);
        assertTrue(buf.height == 24);
        assertTrue(buf.max_scrollback_size == 1000);
    }

    @Test
    //Cursor
    void cursor_test() {
        TermBuffer buf = new TermBuffer(80,24, 10);

        bufferInvariants(buf);

        //the position should be unchanged because screen has currently only one line
        int initial_line = buf.getCursorLine();
        buf.moveCursor(CursorDirection.Down, 20);
        assertEquals(initial_line, buf.getCursorLine());
        bufferInvariants(buf);
        buf.addLine();
        buf.moveCursor(CursorDirection.Down, 20);
        assertEquals(initial_line+1, buf.getCursorLine());
        bufferInvariants(buf);

        // for movement within a line it shouldn't matter that there is no text there
        int initial_col = buf.getCursorColumn();
        buf.moveCursor(CursorDirection.Right, 10);
        assertEquals(initial_col + 10, buf.getCursorColumn());
        bufferInvariants(buf);

        //CHeck that cursor cannot go off screen
        //It doesn't require extra checks because it's 
        //an invariant in bufferInvariants
        buf.moveCursor(CursorDirection.Left, 10000);
        bufferInvariants(buf);
        buf.moveCursor(CursorDirection.Up, 10000);
        bufferInvariants(buf);
        buf.moveCursor(CursorDirection.Right, 100000);
    }

    @Test
    void edit_test() {
        TermBuffer buf = new TermBuffer(80, 24, 100);
        //test insert
        buf.insertText("Hello World!");
        bufferInvariants(buf);
        assertEquals("Hello World!", buf.toString());
        
        //test overwrite
        buf.setCursorPos(0, 6);
        buf.writeText("Test!");
        bufferInvariants(buf);
        assertEquals("Hello Test!!", buf.toString());

        // no difference between overwrite and insert when at end of line
        buf.moveCursor(CursorDirection.Right, 1);
        buf.writeText("World!");
        bufferInvariants(buf);
        assertEquals("Hello Test!!World!", buf.toString());
        buf.moveCursor(CursorDirection.Left, "World!".length());
        buf.insertText(" Hello ");
        buf.addLine();

        //check screen clear
        StringBuffer old_text = new StringBuffer(buf.toString());
        buf.clearScreen();
        assertTrue(buf.screenToString().equals(""));
        //check that scrollbcak still has old text
        old_text.append('\n');
        assertTrue(buf.toString().equals(old_text.toString()));
        
        buf.clearAll();
        assertTrue(buf.toString().equals(""));

    }


} 
