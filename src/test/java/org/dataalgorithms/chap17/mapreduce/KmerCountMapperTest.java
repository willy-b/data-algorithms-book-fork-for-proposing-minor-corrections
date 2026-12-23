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

    @Test
    public void testMapExcludesObviousNonBiologicalFastqLines() throws IOException, InterruptedException {
        TestableKmerCountMapper mapper = new TestableKmerCountMapper();
        mapper.setK(3);

        KmerCountMapper.Context mockContext = Mockito.mock();
        
        LongWritable irrelevantKey = new LongWritable(1L);
        Text value = new Text("@cluster_66:UMI_TTGGGG");

        mapper.map(irrelevantKey, value, mockContext);

        Mockito.verify(mockContext, Mockito.never()).write(new Text("TTG"), new IntWritable(1));
        Mockito.verify(mockContext, Mockito.never()).write(new Text("TGG"), new IntWritable(1));
        Mockito.verify(mockContext, Mockito.never()).write(new Text("GGG"), new IntWritable(1));
    }

    @Test
    public void testMapExcludesObviousNonBiologicalFastqLines2() throws IOException, InterruptedException {
        TestableKmerCountMapper mapper = new TestableKmerCountMapper();
        mapper.setK(3);

        KmerCountMapper.Context mockContext = Mockito.mock();
        
        LongWritable irrelevantKey = new LongWritable(1L);
        // e.g. quality line from https://pmc.ncbi.nlm.nih.gov/articles/PMC2847217/pdf/gkp1137.pdf
        Text value = new Text("3+&$#\"\"\"\"\"\"\"\"\"\"\"7F@71,’\";C?,B;?6B;:EA1EA1EA5’9B:?:#9EA0D@2EA5’:>5?:%A;A8A;?9B;D@/=<?7=9<2A8==");

        mapper.map(irrelevantKey, value, mockContext);

        Mockito.verify(mockContext, Mockito.never()).write(new Text("TTG"), new IntWritable(1));
        Mockito.verify(mockContext, Mockito.never()).write(new Text("TGG"), new IntWritable(1));
        Mockito.verify(mockContext, Mockito.never()).write(new Text("GGG"), new IntWritable(1));
    }
}
