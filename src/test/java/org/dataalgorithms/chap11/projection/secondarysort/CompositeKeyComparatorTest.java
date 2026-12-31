package org.dataalgorithms.chap11.projection.secondarysort;

import org.apache.hadoop.io.WritableComparable;

import org.junit.Test;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

import org.dataalgorithms.util.DateUtil;

public class CompositeKeyComparatorTest {
    @Test
    public void testCompare() {
        CompositeKeyComparator ckc = new CompositeKeyComparator();

        // TODO switch this and the code under test to a timezone invariant representation
        CompositeKey ck1 = new CompositeKey("EY2I3D12PZ", DateUtil.getDate("2013-07-28").getTime(), "T1234");
        CompositeKey ck1b = new CompositeKey("EY2I3D12PZ", DateUtil.getDate("2013-07-28").getTime(), "T1336");
        CompositeKey ck2 = new CompositeKey("EY2I3D12PZ", DateUtil.getDate("2013-07-29").getTime(), "T1590");

        CompositeKey ck3 = new CompositeKey("01YW3O1T38", DateUtil.getDate("2013-07-28").getTime(), "T1237");
        CompositeKey ck4 = new CompositeKey("01YW3O1T38", DateUtil.getDate("2013-07-29").getTime(), "T1572");

        // same customer, sort by date
        assertTrue(ckc.compare(ck1, ck2) < 0);
        assertTrue(ckc.compare(ck2, ck1) > 0);

        assertTrue(ckc.compare(ck3, ck4) < 0);
        assertTrue(ckc.compare(ck4, ck3) > 0);

        assertEquals(0, ckc.compare(ck1, ck1));
        assertEquals(0, ckc.compare(ck2, ck2));
        assertEquals(0, ckc.compare(ck3, ck3));
        assertEquals(0, ckc.compare(ck4, ck4));

        // same customer, same date, sort by transaction id
        assertTrue(ckc.compare(ck1, ck1b) < 0);
        assertTrue(ckc.compare(ck1b, ck1) > 0);

        // different customers, sort by customer
        assertTrue(ckc.compare(ck3, ck1) < 0);
        assertTrue(ckc.compare(ck3, ck2) < 0);

        assertTrue(ckc.compare(ck1, ck3) > 0);
        assertTrue(ckc.compare(ck2, ck3) > 0);
    }
}
