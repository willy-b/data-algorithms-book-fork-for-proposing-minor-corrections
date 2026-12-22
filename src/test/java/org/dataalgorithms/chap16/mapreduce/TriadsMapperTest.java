package org.dataalgorithms.chap16.mapreduce;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import org.apache.hadoop.io.LongWritable;
import edu.umd.cloud9.io.pair.PairOfLongs;

public class TriadsMapperTest {
    @Test
    public void testMap() throws IOException, 
                                 InterruptedException {
        TriadsMapper mapper = new TriadsMapper();
        TriadsMapper.Context mockContext = Mockito.mock();

        PairOfLongs key = new PairOfLongs(1L, 2L);
        LongWritable value = new LongWritable(3L);

        mapper.map(key, value, mockContext);

        Mockito.verify(mockContext).write(key, value);
    }
}
