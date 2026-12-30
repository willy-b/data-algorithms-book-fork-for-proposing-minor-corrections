package org.dataalgorithms.chap24.mapreduce;

import java.util.Map;
import java.io.IOException;

import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.LongWritable;

import org.junit.Test;
import org.mockito.Mockito;

public class FastaCountBaseMapperTest {
    @Test
    public void testMap() throws IOException, InterruptedException {
        FastaCountBaseMapper mapper = new FastaCountBaseMapper();
        FastaCountBaseMapper.Context mockContext = Mockito.mock();

        Object irrelevantKey = new Object();
        Text value = new Text(">Seq1 [organism=Carpodacus mexicanus] C.mexicanus clone 6b actin (act) mRNA, partial cds\nCCTTTATCTAATCTTTGGAGCATGAGCTGGCATAGTTGGAACCGCCCTCAGCCTCCTCATCCGTGCAGAA\nCTTGGACAACCTGGAACTCTTCTAGGAGACGACCAAATTTACAATGTAATCGTCACTGCCCACGCCTTCG");

        mapper.setup(mockContext);
        mapper.map(irrelevantKey, value, mockContext);
        mapper.cleanup(mockContext);

        Mockito.verify(mockContext).write(new Text("" + Character.valueOf('A')), new LongWritable(34L));
        Mockito.verify(mockContext).write(new Text("" + Character.valueOf('C')), new LongWritable(42L));
        Mockito.verify(mockContext).write(new Text("" + Character.valueOf('T')), new LongWritable(36L));
        Mockito.verify(mockContext).write(new Text("" + Character.valueOf('G')), new LongWritable(28L));
    }
}
