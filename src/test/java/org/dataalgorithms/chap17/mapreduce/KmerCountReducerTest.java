package org.dataalgorithms.chap17.mapreduce;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.IntWritable;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;

import java.util.List;

public class KmerCountReducerTest {
    // note that the code provided by the author counts all kmers without sorting/filtering for the top N,
    // the Spark solution provided, though, does solve for top N.
    @Test
    public void testReduce() throws IOException, InterruptedException {
        KmerCountReducer reducer = new KmerCountReducer();
        KmerCountReducer.Context mockContext = Mockito.mock();

        Text key = new Text("CAC");
        List<IntWritable> values = List.of(new IntWritable(1), new IntWritable(1), new IntWritable(1));
        reducer.reduce(key, values, mockContext);

        Mockito.verify(mockContext).write(key, new IntWritable(3));
    }
}
