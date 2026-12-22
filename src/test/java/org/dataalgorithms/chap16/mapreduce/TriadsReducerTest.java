package org.dataalgorithms.chap16.mapreduce;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import edu.umd.cloud9.io.pair.PairOfLongs;

public class TriadsReducerTest {
    @Test
    public void testReduceWhenZeroAbsent() throws IOException, 
                                    InterruptedException {
        TriadsReducer reducer = new TriadsReducer();
        TriadsReducer.Context mockContext = Mockito.mock();

        PairOfLongs key = new PairOfLongs(1L, 2L);
        List<LongWritable> values = List.of(new LongWritable(3L), new LongWritable(4L));
        reducer.reduce(key, values, mockContext);

        Mockito.verify(mockContext, Mockito.never()).write(new Text("1,2,3"), new Text(""));
        Mockito.verify(mockContext, Mockito.never()).write(new Text("1,2,4"), new Text(""));
    }

    @Test
    public void testReduceWhenZeroPresent() throws IOException, 
                                    InterruptedException {
        TriadsReducer reducer = new TriadsReducer();
        TriadsReducer.Context mockContext = Mockito.mock();

        PairOfLongs key = new PairOfLongs(1L, 2L);
        List<LongWritable> values = List.of(new LongWritable(0L), new LongWritable(3L), new LongWritable(4L));
        reducer.reduce(key, values, mockContext);

        Mockito.verify(mockContext).write(new Text("1,2,3"), new Text(""));
        Mockito.verify(mockContext).write(new Text("1,2,4"), new Text(""));
    }
}
