package term_buffer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LineTest {

    @Test
    void stringTest(){
        String str = "Hello World!";
        TermLine line = new TermLine(str, new TermAttribute());
        assertTrue(str.equals(line.toString()));
    }

}
