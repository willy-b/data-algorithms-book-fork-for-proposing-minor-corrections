package org.dataalgorithms.chap24.mapreduce;

import org.apache.hadoop.io.Text;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class BaseComparatorTest {
    @Test
    public void testCompare() {
        BaseComparator bc = new BaseComparator();
        assertEquals(0, bc.compare(new Text("A"), new Text("a")));
        assertTrue(bc.compare(new Text("A"), new Text("C")) < 0);
        assertTrue(bc.compare(new Text("a"), new Text("C")) < 0);
        assertTrue(bc.compare(new Text("a"), new Text("c")) < 0);
        assertTrue(bc.compare(new Text("A"), new Text("c")) < 0);
        assertTrue(bc.compare(new Text("C"), new Text("A")) > 0);
        assertTrue(bc.compare(new Text("C"), new Text("a")) > 0);
        assertTrue(bc.compare(new Text("c"), new Text("a")) > 0);
        assertTrue(bc.compare(new Text("c"), new Text("A")) > 0);
    }
}
