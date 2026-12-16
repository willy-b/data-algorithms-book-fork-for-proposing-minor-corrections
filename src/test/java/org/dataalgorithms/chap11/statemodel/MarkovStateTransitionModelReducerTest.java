package org.dataalgorithms.chap11.statemodel;

import java.io.IOException;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Reducer;
import edu.umd.cloud9.io.pair.PairOfStrings;
import java.util.List;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;

public class MarkovStateTransitionModelReducerTest {
    @Test
    public void testReduce() throws IOException, InterruptedException {
        MarkovStateTransitionModelReducer reducer = new MarkovStateTransitionModelReducer();
        MarkovStateTransitionModelReducer.Context mockContext = Mockito.mock();

        PairOfStrings key = new PairOfStrings("MG", "ML");
        List<IntWritable> values = List.of(new IntWritable(1), new IntWritable(1));

        reducer.reduce(key, values, mockContext);

        Mockito.verify(mockContext).write(new Text("MG,ML"), new IntWritable(2));
    }
}
