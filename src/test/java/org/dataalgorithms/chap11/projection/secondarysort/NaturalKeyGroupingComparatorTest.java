package org.dataalgorithms.chap11.projection.secondarysort;

import org.apache.hadoop.io.WritableComparable;

import org.junit.Test;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

import org.dataalgorithms.util.DateUtil;

public class NaturalKeyGroupingComparatorTest {
    @Test
    public void testCompare() {
        NaturalKeyGroupingComparator nkgc = new NaturalKeyGroupingComparator();
        
        CompositeKey ck1 = new CompositeKey("EY2I3D12PZ", DateUtil.getDate("2013-07-28").getTime(), "T12345");
        CompositeKey ck2 = new CompositeKey("EY2I3D12PZ", DateUtil.getDate("2013-07-29").getTime(), "T12549");

        CompositeKey ck3 = new CompositeKey("01YW3O1T38", DateUtil.getDate("2013-07-28").getTime(), "T12300");
        CompositeKey ck4 = new CompositeKey("01YW3O1T38", DateUtil.getDate("2013-07-29").getTime(), "T12560");

        assertEquals(0, nkgc.compare(ck1, ck2));
        assertEquals(0, nkgc.compare(ck3, ck4));

        assertTrue(nkgc.compare(ck3, ck1) < 0);
        assertTrue(nkgc.compare(ck1, ck3) > 0);

        assertTrue(nkgc.compare(ck4, ck2) < 0);
        assertTrue(nkgc.compare(ck2, ck4) > 0);
    }
}
