package org.dataalgorithms.chap24.mapreduce;

import java.io.IOException;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.LongWritable;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

public class FastqCountBaseReducerTest {
    @Test
    public void testReducer() throws IOException, InterruptedException {
        FastqCountBaseReducer reducer = new FastqCountBaseReducer();
        FastqCountBaseReducer.Context mockContext = Mockito.mock();

        Text key = new Text("a");
        List<LongWritable> values = List.of(new LongWritable(34L), new LongWritable(66L));
        reducer.reduce(key, values, mockContext);
        
        Mockito.verify(mockContext).write(key, new LongWritable(100L));
    }
}
