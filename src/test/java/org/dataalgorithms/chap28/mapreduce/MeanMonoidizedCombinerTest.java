package org.dataalgorithms.chap28.mapreduce;

import java.io.IOException;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.Reducer.Context;
import edu.umd.cloud9.io.pair.PairOfLongInt;
import java.util.List;

import org.junit.Test;
import org.mockito.Mockito;

public class MeanMonoidizedCombinerTest {
    @Test
    public void testReduce() throws IOException, InterruptedException {
        MeanMonoidizedCombiner combiner = new MeanMonoidizedCombiner();
        MeanMonoidizedCombiner.Context mockContext = Mockito.mock();

       Text key = new Text("key1");
       List<PairOfLongInt> values = List.of(new PairOfLongInt(1L, 1), new PairOfLongInt(2L, 2));

        combiner.reduce(key, values, mockContext);

        Mockito.verify(mockContext).write(key, new PairOfLongInt(3L, 3));
    }
}
