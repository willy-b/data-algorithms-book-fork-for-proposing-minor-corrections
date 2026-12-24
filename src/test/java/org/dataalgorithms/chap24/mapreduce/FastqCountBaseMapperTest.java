package org.dataalgorithms.chap24.mapreduce;

import java.io.IOException;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;

import org.junit.Test;
import org.mockito.Mockito;

public class FastqCountBaseMapperTest {
    @Test
    public void testMap() throws IOException, InterruptedException {
        FastqCountBaseMapper mapper = new FastqCountBaseMapper();
        FastqCountBaseMapper.Context mockContext = Mockito.mock();

        Object irrelevantKey = new Object();
        // newlines replaced by ",;," as added by preprocessing in FastqRecordReader
        Text value = new Text("@cluster_2:UMI_ATTCCG,;,TTTCCGGGGCACATAATCTTCAGCCGGGCGC,;,+\n;9C;=;=<9@4868>9:67AA<9>65<=>591");

        mapper.setup(mockContext);
        mapper.map(irrelevantKey, value, mockContext);
        mapper.cleanup(mockContext);
        // FastqCountBaseMapper uses lowercase, unlike FastaCountBaseMapper (author's choice)
        Mockito.verify(mockContext).write(new Text("" + Character.valueOf('a')), new LongWritable(5L));
        Mockito.verify(mockContext).write(new Text("" + Character.valueOf('c')), new LongWritable(10L));
        Mockito.verify(mockContext).write(new Text("" + Character.valueOf('t')), new LongWritable(7L));
        Mockito.verify(mockContext).write(new Text("" + Character.valueOf('g')), new LongWritable(9L));
    }
}
