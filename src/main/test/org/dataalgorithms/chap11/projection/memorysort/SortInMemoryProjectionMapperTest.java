package org.dataalgorithms.chap11.projection.memorysort;

import java.util.Date;
import java.io.IOException;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.LongWritable;

import edu.umd.cloud9.io.pair.PairOfLongInt;

import org.dataalgorithms.util.DateUtil;

import org.junit.Test;
import org.mockito.Mockito;

public class SortInMemoryProjectionMapperTest {
    @Test
    public void testMap() throws IOException, InterruptedException {
        SortInMemoryProjectionMapper mapper = new SortInMemoryProjectionMapper();
        SortInMemoryProjectionMapper.Context mockContext = Mockito.mock();

        LongWritable irrelevantKey = new LongWritable(1L);
        Text value = new Text("EY2I3D12PZ,1382705171,2013-07-29,28");

        mapper.map(irrelevantKey, value, mockContext);

        Mockito.verify(mockContext).write(new Text("EY2I3D12PZ"), new PairOfLongInt(DateUtil.getDateAsMilliSeconds("2013-07-29"),28L));
    }
}
