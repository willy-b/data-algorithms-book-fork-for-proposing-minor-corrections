package org.dataalgorithms.chap12.mapreduce;

import org.apache.commons.lang.StringUtils;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.fs.Path;

import java.util.Random;
import java.util.List;
import java.io.IOException;

import org.junit.Test;
import org.mockito.Mockito;

class TestableReservoirSamplerReducer extends ReservoirSamplerReducer {
    public void setK(int k) {
         this.k = k;
    }
    public void setRandom(Random random) {
         this.random = random;
    }
    public Random getRandom() {
         return this.random;
    }
    public int getTotalCount() {
         return this.totalCount;
    }
}

public class ReservoirSamplerReducerTest {
    @Test
    public void testReduceNoNonReplacementEffectsYet() throws IOException, InterruptedException {
         TestableReservoirSamplerReducer reducer = new TestableReservoirSamplerReducer();
         reducer.setK(3);
         Random mockRandom = Mockito.mock();
         reducer.setRandom(mockRandom);
         // first sample (index 1 within it), then 2nd sample (index 1 within it), then first sample again (index 0 within it)
         Mockito.when(reducer.getRandom().nextDouble()).thenReturn(0.599).thenReturn(0.6001).thenReturn(0.1);
         Mockito.when(reducer.getRandom().nextInt(3)).thenReturn(1).thenReturn(1);
         Mockito.when(reducer.getRandom().nextInt(2)).thenReturn(0);
         // todo , one where affected by sample without replacement
         TestableReservoirSamplerReducer.Context mockContext = Mockito.mock();

         List<ReservoirMapResult> values = List.of(
                                                        new ReservoirMapResult(6, List.of(new Text("4.5 5.0"), new Text("1.5 2.0"), new Text("3.5 5.0"))), 
                                                        new ReservoirMapResult(4, List.of(new Text("1.0 1.0"), new Text("3.0 4.0"), new Text("5.0 7.0")))
                                                        );
         reducer.reduce(NullWritable.get(), values, mockContext);
         Mockito.verify(mockContext).write(NullWritable.get(), new Text("1.5 2.0"));
         Mockito.verify(mockContext).write(NullWritable.get(), new Text("3.0 4.0"));
         Mockito.verify(mockContext).write(NullWritable.get(), new Text("4.5 5.0"));
    }

    @Test
    public void testReduceWithNonReplacementEffects() throws IOException, InterruptedException {
         TestableReservoirSamplerReducer reducer = new TestableReservoirSamplerReducer();
         reducer.setK(3);
         Random mockRandom = Mockito.mock();
         reducer.setRandom(mockRandom);
         // first sample (index 0 within it), then 2nd sample (index 1 within it), then first sample again (index 0 within it)
         Mockito.when(reducer.getRandom().nextDouble()).thenReturn(0.599).thenReturn(0.6001).thenReturn(0.1);
         Mockito.when(reducer.getRandom().nextInt(3)).thenReturn(0).thenReturn(1);
         Mockito.when(reducer.getRandom().nextInt(2)).thenReturn(0);
         TestableReservoirSamplerReducer.Context mockContext = Mockito.mock();

         List<ReservoirMapResult> values = List.of(
                                                        new ReservoirMapResult(6, List.of(new Text("4.5 5.0"), new Text("1.5 2.0"), new Text("3.5 5.0"))), 
                                                        new ReservoirMapResult(4, List.of(new Text("1.0 1.0"), new Text("3.0 4.0"), new Text("5.0 7.0")))
                                                        );
         reducer.reduce(NullWritable.get(), values, mockContext);
         Mockito.verify(mockContext).write(NullWritable.get(), new Text("4.5 5.0"));
         Mockito.verify(mockContext).write(NullWritable.get(), new Text("3.0 4.0"));
         Mockito.verify(mockContext).write(NullWritable.get(), new Text("1.5 2.0"));
    }
}
