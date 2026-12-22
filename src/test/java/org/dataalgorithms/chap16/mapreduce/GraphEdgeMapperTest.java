package org.dataalgorithms.chap16.mapreduce;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.LongWritable;

public class GraphEdgeMapperTest {
    @Test
    public void testMap() throws IOException, InterruptedException {
        GraphEdgeMapper mapper = new GraphEdgeMapper();
        GraphEdgeMapper.Context mockContext = Mockito.mock();

        LongWritable irrelevantKey = new LongWritable(1L);

        mapper.map(irrelevantKey, new Text("1 2"), mockContext);
        LongWritable one = new LongWritable(1L);
        LongWritable two = new LongWritable(2L);
        Mockito.verify(mockContext).write(one, two);
        Mockito.verify(mockContext).write(two, one);
    }
}
