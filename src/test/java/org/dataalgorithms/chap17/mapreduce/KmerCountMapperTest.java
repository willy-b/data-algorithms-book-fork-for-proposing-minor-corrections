package org.dataalgorithms.chap17.mapreduce;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.conf.Configuration;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;

class TestableKmerCountMapper extends KmerCountMapper {
    public void setK(int k) {
        this.k = k;
    }
    public int getK() {
        return this.k;
    }
}

public class KmerCountMapperTest {
    @Test
    public void testMap() throws IOException, InterruptedException {
        TestableKmerCountMapper mapper = new TestableKmerCountMapper();
        mapper.setK(3);

        KmerCountMapper.Context mockContext = Mockito.mock();
        
        LongWritable irrelevantKey = new LongWritable(1L);
        Text value = new Text("CACACACAGT");

        mapper.map(irrelevantKey, value, mockContext);
        Mockito.verify(mockContext, Mockito.times(3)).write(new Text("CAC"), new IntWritable(1));
        Mockito.verify(mockContext, Mockito.times(3)).write(new Text("ACA"), new IntWritable(1));
        Mockito.verify(mockContext).write(new Text("CAG"), new IntWritable(1));
        Mockito.verify(mockContext).write(new Text("AGT"), new IntWritable(1));
    }
}
