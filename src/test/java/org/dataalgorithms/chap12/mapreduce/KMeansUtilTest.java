package org.dataalgorithms.chap12.mapreduce;

import org.junit.Test;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class KMeansUtilTest {
    @Test
    public void testCalculateDistance() {
        KMeansVector kmv = KMeansVector.zeroVector(3);

        KMeansVector kmv1 = new KMeansVector(List.of(3.0,0.0,0.0));
        KMeansVector kmv2 = new KMeansVector(List.of(0.0,3.0,0.0));
        KMeansVector kmv3 = new KMeansVector(List.of(0.0,0.0,3.0));

        assertEquals(3.0, KMeansUtil.EuclideanDistance.calculateDistance(kmv, kmv1), 0.001);
        assertEquals(3.0, KMeansUtil.EuclideanDistance.calculateDistance(kmv, kmv2), 0.001);
        assertEquals(3.0, KMeansUtil.EuclideanDistance.calculateDistance(kmv, kmv3), 0.001);

        assertEquals(Math.sqrt(2), KMeansUtil.EuclideanDistance.calculateDistance(new KMeansVector(List.of(1.0,1.0)), new KMeansVector(List.of(2.0,2.0))), 0.001);
    }

    @Test
    public void testCalculateDistanceThrowsAnIllegalArgumentException() {
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> {
                double distance = KMeansUtil.EuclideanDistance.calculateDistance(new KMeansVector(List.of(2.0,2.0)), new KMeansVector(List.of(2.0)));
            });
        assertEquals("can only calculate distance between non-null vectors of the same size", iae.getMessage());

        iae = assertThrows(IllegalArgumentException.class, () -> {
                double distance = KMeansUtil.EuclideanDistance.calculateDistance(new KMeansVector(List.of(2.0,2.0)), null);
            });
        assertEquals("can only calculate distance between non-null vectors of the same size", iae.getMessage());

        iae = assertThrows(IllegalArgumentException.class, () -> {
                double distance = KMeansUtil.EuclideanDistance.calculateDistance(null, null);
            });
        assertEquals("can only calculate distance between non-null vectors of the same size", iae.getMessage());

        iae = assertThrows(IllegalArgumentException.class, () -> {
                double distance = KMeansUtil.EuclideanDistance.calculateDistance(null, new KMeansVector(List.of(2.0,2.0)));
            });
        assertEquals("can only calculate distance between non-null vectors of the same size", iae.getMessage());
    }


}
