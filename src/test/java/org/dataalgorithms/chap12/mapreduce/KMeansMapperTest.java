package org.dataalgorithms.chap12.mapreduce;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.LongWritable;

import java.io.IOException;
import java.util.List;

import org.junit.Test;
import org.mockito.Mockito;

public class KMeansMapperTest {
    @Test
    public void testMap() throws IOException, InterruptedException {
        KMeansMapper mapper = new KMeansMapper();
        mapper.centroids = List.of(
                                   new KMeansVector(List.of(10.0, 15.0)),
                                   new KMeansVector(List.of(1.0, 1.0)) // this centroid is closer to the vector we are providing
                                   );
        KMeansMapper.Context mockContext = Mockito.mock();

        LongWritable irrelevantKey = new LongWritable(1L);
        Text value = new Text("1.5 2.0");

        mapper.map(irrelevantKey, value, mockContext);

        Mockito.verify(mockContext).write(new KMeansVector(List.of(1.0, 1.0)), new KMeansVector(List.of(1.5, 2.0)));
    }
}
