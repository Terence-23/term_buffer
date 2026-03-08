package term_buffer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;



public class TermLine extends ArrayList<TermChar> {

    TermLine() {
        super();
    }
    TermLine(String txt, TermAttribute attr) {
        super(txt.length());

        for (int i = 0; i < txt.length(); ++i) {
            char c = txt.charAt(i);
            this.add(new TermChar(c, attr));
        }

    }
    TermLine(List<TermChar> chars){
        super(chars.size());
        for (TermChar termChar : chars) {
            this.add(termChar);
            
        }
    }

    ArrayList<TermChar> insertWithOverflow(
            ArrayList<TermChar> chars, 
            int max_size, 
            int position) {
        
        int overflow_size = Math.max(0,this.size() + chars.size() - max_size);
        int new_size = Math.min(this.size() + chars.size(), max_size);
        this.ensureCapacity(new_size);
        ArrayList<TermChar> overflow = new ArrayList<>(overflow_size);

        //calculate how many inserted characters overflow
        int insert_overflow = position + chars.size() - max_size;
        
        // If all of the Line past position overflows
        if (insert_overflow >= 0) {
            for (int i = chars.size() - insert_overflow; i < chars.size(); i++){
                overflow.add(chars.get(i));
            }
            for (int i = position; i < this.size(); ++i) {
                overflow.add(this.get(i));
            }
            this.removeRange(position, this.size());
            for (int i = 0; i < chars.size() - insert_overflow; ++i) {
                this.add(chars.get(i));
            }
         
        }
        //if some of line remains after write
        else {
            int chars_after_pos = this.size()-position;
            //chars from line that are at the end of the line after insert
            int chars_after_insert = -insert_overflow;
            ArrayList<TermChar> temp = 
                new ArrayList<>(Math.min(chars_after_insert, chars_after_pos));
            int index = position;
            for (int i = 0; i < chars_after_insert && index < this.size(); ++i) {
                temp.add(this.get(index));
                index++;
            }
            for (; index < this.size(); index++) {
                overflow.add(this.get(index));
            }
            this.removeRange(position, this.size());
            for (TermChar c: chars) {
                this.add(c);
            }
            for (TermChar c: temp) {
                this.add(c);
            }
        }
        return overflow;
    }
    
    ArrayList<TermChar> insertWithOverflow(TermChar character, int max_size, int position) {
        ArrayList<TermChar> chars = new ArrayList<>(1);
        chars.add(character);
        return insertWithOverflow(chars, max_size, position);
    }

    ArrayList<TermChar> overwriteWithOverflow(
            ArrayList<TermChar> chars, 
            int max_size, 
            int position
            ){
        //because we overwrite only possible overflow is in the chars array.

        int overflow_count = Math.max(0,position + chars.size() - max_size);
        ArrayList<TermChar> overflow = new ArrayList<>(overflow_count);
        if (overflow_count > 0){
            for(int i = chars.size() - overflow_count; i < chars.size(); ++i) {
                overflow.add(chars.get(i));
            }
            this.removeRange(position, size());
            for (int i = 0 ; i< chars.size() - overflow_count; ++i){
                this.add(chars.get(i));
            }
        }else{
            int index = position;
            int i = 0;
            for(; i< chars.size() && index < this.size(); ++i){
                this.set(index, chars.get(i));
                index++;
            }
            for (; i< chars.size() ; ++i){
                this.add(chars.get(i));
            }
        }        
        return overflow;
    }
    
    ArrayList<TermChar> overwriteWithOverflow(TermChar character, int max_size, int position) {
        ArrayList<TermChar> chars = new ArrayList<>(1);
        chars.add(character);
        return overwriteWithOverflow(chars, max_size, position);
    }

    void fill(TermChar character, int new_size){
        this.removeRange(0, this.size());
        this.ensureCapacity(new_size);
        for(int i = 0; i < new_size; ++i) { 
            this.add(character);
        }
    }

    @Override
    public String toString() {
        StringBuffer out = new StringBuffer(this.size());
        for (TermChar c : this) {
            // ignore empty characters in the text of each line
            if (!c.isEmpty()) {
                out.append(c.getVal());
            } 
        }
        return out.toString();
    }

}


