package org.dataalgorithms.chap17.mapreduce;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

public class KmerUtilTest {
    @Test
    public void testGetKmer() {
        String str = "CACACACAGT";
        assertEquals("CAC", KmerUtil.getKmer(str, 0, 3));
        assertEquals("ACA", KmerUtil.getKmer(str, 1, 3));
        assertEquals("CAC", KmerUtil.getKmer(str, 2, 3));
        assertEquals("ACA", KmerUtil.getKmer(str, 3, 3));
        assertEquals("CAC", KmerUtil.getKmer(str, 4, 3));
        assertEquals("ACA", KmerUtil.getKmer(str, 5, 3));
        assertEquals("CAG", KmerUtil.getKmer(str, 6, 3));
        assertEquals("AGT", KmerUtil.getKmer(str, 7, 3));
        assertNull(KmerUtil.getKmer(str, 8, 3));
        assertNull(KmerUtil.getKmer(str, 9, 3));
    }

    public void testGetKmerExceptionKLTE0() {
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> {
                KmerUtil.getKmer(null, 0, 3);
                                                    });
        assertEquals("cannot get Kmers from a null string!", iae.getMessage());

        iae = assertThrows(IllegalArgumentException.class, () -> {
                KmerUtil.getKmer("CACACACAGT", -1, 3);
                                                    });
        assertEquals("start parameter must be >= 0!", iae.getMessage());

        iae = assertThrows(IllegalArgumentException.class, () -> {
                KmerUtil.getKmer("CACACACAGT", 0, 0);
                                                    });
        assertEquals("k must be greater than 0!", iae.getMessage());
    }
}
