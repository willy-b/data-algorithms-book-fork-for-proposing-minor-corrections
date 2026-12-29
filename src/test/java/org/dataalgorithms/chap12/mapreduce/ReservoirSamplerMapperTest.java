package org.dataalgorithms.chap12.mapreduce;

import org.junit.Test;
import org.mockito.Mockito;
import org.apache.hadoop.io.NullWritable;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.fs.Path;
import java.util.Random;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.io.IOException;

class TestableReservoirSamplerMapper extends ReservoirSamplerMapper {
    public void setK(int k) {
        this.k = k;
    }
    public void setSample(String[] sample) {
        this.sample = sample;
    }
    public void setRandom(Random random) {
        this.random = random;
    }

    public Random getRandom() {
        return this.random;
    }
}

public class ReservoirSamplerMapperTest {
    @Test
    public void testMapKeepsFirstKEntriesNotRandom() throws IOException, InterruptedException {
        TestableReservoirSamplerMapper mapper = new TestableReservoirSamplerMapper();
        mapper.setK(3);
        mapper.setSample(new String[3]);
        Random mockRandom = Mockito.mock();
        mapper.setRandom(mockRandom); // controllable mock random
        // should not be invoked but let's stub it in case
        Mockito.when(mapper.getRandom().nextInt(1)).thenReturn(0);
        Mockito.when(mapper.getRandom().nextInt(2)).thenReturn(1);
        Mockito.when(mapper.getRandom().nextInt(3)).thenReturn(0); // intentionally skip 2, though won't be called in this test, to be unambiguous that sample[2] is not set by random
        ReservoirSamplerMapper.Context mockContext = Mockito.mock();

        LongWritable irrelevantKey = new LongWritable(1L);

        Text value = new Text("1.0 1.0");
        mapper.map(irrelevantKey, value, mockContext);

        irrelevantKey = new LongWritable(1L);
        value = new Text("1.5 2.0");
        mapper.map(irrelevantKey, value, mockContext);

        irrelevantKey = new LongWritable(1L);
        value = new Text("3.0 4.0");
        mapper.map(irrelevantKey, value, mockContext);

        mapper.cleanup(mockContext);

        // random number generator should not have been invoked
        Mockito.verify(mapper.getRandom(), Mockito.never()).nextInt(1);
        Mockito.verify(mapper.getRandom(), Mockito.never()).nextInt(2);
        Mockito.verify(mapper.getRandom(), Mockito.never()).nextInt(3);

        Mockito.verify(mockContext).write(NullWritable.get(), new ReservoirMapResult(3, List.of(new Text("1.0 1.0"), new Text("1.5 2.0"), new Text("3.0 4.0"))));
    }

    @Test
    public void testMap() throws IOException, InterruptedException {
        TestableReservoirSamplerMapper mapper = new TestableReservoirSamplerMapper();
        mapper.setK(3);
        mapper.setSample(new String[3]);
        mapper.setRandom(Mockito.mock()); // controllable mock random

        // should not be invoked but let's stub it in case
        Mockito.when(mapper.getRandom().nextInt(1)).thenReturn(0);
        Mockito.when(mapper.getRandom().nextInt(2)).thenReturn(1);
        Mockito.when(mapper.getRandom().nextInt(3)).thenReturn(0); // intentionally skip 2, though won't be called in this test, to be unambiguous that sample[2] is not set by random

        Mockito.when(mapper.getRandom().nextInt(4)).thenReturn(3);
        Mockito.when(mapper.getRandom().nextInt(5)).thenReturn(2);
        Mockito.when(mapper.getRandom().nextInt(6)).thenReturn(0);
        ReservoirSamplerMapper.Context mockContext = Mockito.mock();

        LongWritable irrelevantKey = new LongWritable(1L);

        Text value = new Text("1.0 1.0");
        mapper.map(irrelevantKey, value, mockContext);

        irrelevantKey = new LongWritable(1L);
        value = new Text("1.5 2.0");
        mapper.map(irrelevantKey, value, mockContext);

        irrelevantKey = new LongWritable(1L);
        value = new Text("3.0 4.0");
        mapper.map(irrelevantKey, value, mockContext);

        value = new Text("5.0 7.0");
        mapper.map(irrelevantKey, value, mockContext);

        irrelevantKey = new LongWritable(1L);
        value = new Text("3.5 5.0");
        mapper.map(irrelevantKey, value, mockContext);

        irrelevantKey = new LongWritable(1L);
        value = new Text("4.5 5.0");
        mapper.map(irrelevantKey, value, mockContext);

        mapper.cleanup(mockContext);

        // random number generator should not have been invoked
        Mockito.verify(mapper.getRandom(), Mockito.never()).nextInt(1);
        Mockito.verify(mapper.getRandom(), Mockito.never()).nextInt(2);
        Mockito.verify(mapper.getRandom(), Mockito.never()).nextInt(3);

        Mockito.verify(mockContext).write(NullWritable.get(), new ReservoirMapResult(6, List.of(new Text("4.5 5.0"), new Text("1.5 2.0"), new Text("3.5 5.0"))));
    }
}
