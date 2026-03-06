package term_buffer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CharTest {
    
    @Test
    // Test empty character
    public void emptyChar() {
        TermAttribute attr = new TermAttribute();
        attr.background = TermColor.Bright_Black;
        attr.flags = new StyleFlags(false, true, false);
        TermChar c = new TermChar(attr);
        assertTrue(c.attr.flags.isBold());
        assertFalse(c.attr.flags.isUnderline());
        assertTrue(c.attr.foreground == TermColor.Default);
        assertTrue(c.attr.background == TermColor.Bright_Black);
        
        assertThrows(RuntimeException.class, () -> { c.getVal(); });

        c.setVal('l');
        assertEquals('l', c.getVal());
        
    }

}
