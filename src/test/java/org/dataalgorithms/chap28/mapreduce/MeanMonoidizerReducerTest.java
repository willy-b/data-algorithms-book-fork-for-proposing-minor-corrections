package org.dataalgorithms.chap28.mapreduce;

import java.io.IOException;
import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.Text;
import edu.umd.cloud9.io.pair.PairOfLongInt;
import java.util.List;

import org.junit.Test;
import org.mockito.Mockito;

public class MeanMonoidizerReducerTest {
   @Test
   public void testReducer() throws IOException, InterruptedException {
       MeanMonoidizedReducer reducer = new MeanMonoidizedReducer();
       MeanMonoidizedReducer.Context mockContext = Mockito.mock();

       Text key = new Text("key1");
       List<PairOfLongInt> values = List.of(new PairOfLongInt(3L, 3), new PairOfLongInt(10L, 10));
       reducer.reduce(key, values, mockContext);

       Mockito.verify(mockContext).write(key, new DoubleWritable(1.0));
   }
}
