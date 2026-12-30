package org.dataalgorithms.chap12.mapreduce;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.mockito.Mockito;

public class KMeansVectorTest {
    @Test
    public void testNoArgsConstruct() {
        KMeansVector kmv = new KMeansVector();

        assertNotNull(kmv);
        assertEquals(0, kmv.size());
        assertEquals("", kmv.toString());
    }

    @Test
    public void testConstruct() {
        KMeansVector kmv = new KMeansVector(List.of(1.0, 2.0));
        assertNotNull(kmv);
        assertEquals(2, kmv.size());
        assertEquals("1.0 2.0", kmv.toString());
    }

    @Test
    public void testZeroVector() {
        KMeansVector kmv = KMeansVector.zeroVector(2);
        assertNotNull(kmv);
        assertEquals(2, kmv.size());
        assertEquals(Double.valueOf(0.0), kmv.get(0));
        assertEquals(Double.valueOf(0.0), kmv.get(1));
        assertEquals(new KMeansVector(List.of(0.0, 0.0)), kmv);
    }

    @Test
    public void testZeroVectorThrowsExceptionOnNegativeD() {
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class,
                                                    () -> {
                                                        KMeansVector.zeroVector(-1);
                                                    });
        assertEquals("d must be non-negative", iae.getMessage());
    }

    @Test
    public void testPlusequal() {
        KMeansVector kmv = new KMeansVector(List.of(1.0,2.0));
        kmv.plusequal(new KMeansVector(List.of(3.0, 4.0)));
        assertEquals(new KMeansVector(List.of(4.0, 6.0)), kmv);
    }

    @Test
    public void testDivideequal() {
        KMeansVector kmv = new KMeansVector(List.of(1.0, 2.0));
        kmv.divideequal(2.0);
        assertEquals(new KMeansVector(List.of(0.5, 1.0)), kmv);
    }

    // todo mock DataInput/DataOutput, test readFields/write

    @Test
    public void testCompareTo() {
        KMeansVector kmv1 = new KMeansVector(List.of(1.0, 2.0));
        KMeansVector kmv2 = new KMeansVector(List.of(1.0, 3.0));
        KMeansVector kmv3 = new KMeansVector(List.of(1.0));

        assertEquals(0, kmv1.compareTo(kmv1));
        assertTrue(kmv1.compareTo(kmv2) < 0);
        assertTrue(kmv2.compareTo(kmv1) > 0);
        assertTrue(kmv1.compareTo(kmv3) > 0);
        assertTrue(kmv3.compareTo(kmv1) < 0);
        assertTrue(kmv2.compareTo(kmv3) > 0);
        assertTrue(kmv3.compareTo(kmv2) < 0);
        assertTrue(kmv3.compareTo(KMeansVector.zeroVector(0)) > 0);
    }
}

