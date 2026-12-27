package org.dataalgorithms.chap28.mapreduce;

import java.io.IOException;

import org.junit.Test;
import org.mockito.Mockito;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import edu.umd.cloud9.io.pair.PairOfLongInt;

public class MeanMonoidizedMapperTest {
    @Test
    public void testMap() throws IOException, InterruptedException {
        MeanMonoidizedMapper mapper = new MeanMonoidizedMapper();
        MeanMonoidizedMapper.Context mockContext = Mockito.mock();

        Text key = new Text("key1");
        LongWritable value = new LongWritable(1L);
        mapper.map(key, value, mockContext);

        Mockito.verify(mockContext).write(key, new PairOfLongInt(value.get(), 1));
    }
}
