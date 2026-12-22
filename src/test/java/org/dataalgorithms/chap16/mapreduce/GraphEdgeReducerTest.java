package org.dataalgorithms.chap16.mapreduce;

import java.io.IOException;

import org.junit.Test;
import org.mockito.Mockito;

import org.apache.hadoop.io.LongWritable;
import edu.umd.cloud9.io.pair.PairOfLongs;

import java.util.List;

public class GraphEdgeReducerTest {
    @Test
    public void testReduce() throws IOException, InterruptedException {
        GraphEdgeReducer reducer = new GraphEdgeReducer();
        GraphEdgeReducer.Context mockContext = Mockito.mock();
        // 
        LongWritable ten = new LongWritable(10L);
        List<LongWritable> values = List.of(new LongWritable(2L),new LongWritable(4L),new LongWritable(3L), new LongWritable(11L));
        reducer.reduce(ten, values, mockContext);
        // 10 , [2,4,3,11]

        // preparing output useful for finding intersection of neighbors and neighbors of neighbors
        // per the book, a MapReduce algorithm inspired by the "forward" algorithm 
        // archived at https://web.archive.org/web/20210507043335/https://i11www.iti.kit.edu/extra/publications/sw-fclt-05_wea.pdf

        // neighbors, directly connected pair (value 0)
        // expect ((10, 2) , 0), ((10, 4) , 0), ((10, 3) , 0), ((10, 11) , 0)
        Mockito.verify(mockContext).write(new PairOfLongs(10L, 2L), new LongWritable(0L));
        Mockito.verify(mockContext).write(new PairOfLongs(10L, 4L), new LongWritable(0L));
        Mockito.verify(mockContext).write(new PairOfLongs(10L, 3L), new LongWritable(0L));
        Mockito.verify(mockContext).write(new PairOfLongs(10L, 11L), new LongWritable(0L));
        // share a common neighbor (neighbors of neighbors check), if intersect with a directly-connected/neighbors emission (with value 0) then there is a triangle
        // expect ((2, 3), 10), ((2, 4), 10), ((2,11), 10), ((3,4), 10), ((3,11), 10),((4,11), 10)
        Mockito.verify(mockContext).write(new PairOfLongs(2L, 3L), new LongWritable(10L));
        Mockito.verify(mockContext).write(new PairOfLongs(2L, 4L), new LongWritable(10L));
        Mockito.verify(mockContext).write(new PairOfLongs(2L, 11L), new LongWritable(10L));
        Mockito.verify(mockContext).write(new PairOfLongs(3L, 4L), new LongWritable(10L));
        Mockito.verify(mockContext).write(new PairOfLongs(3L, 11L), new LongWritable(10L));
        Mockito.verify(mockContext).write(new PairOfLongs(4L, 11L), new LongWritable(10L));
    }
}
