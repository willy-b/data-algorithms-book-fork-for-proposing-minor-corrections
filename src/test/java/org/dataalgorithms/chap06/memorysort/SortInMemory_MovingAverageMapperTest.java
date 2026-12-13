package org.dataalgorithms.chap06.memorysort;

import org.junit.Test;
import org.mockito.Mockito;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.LongWritable;

import java.io.IOException;
import java.util.Date;
import org.dataalgorithms.util.DateUtil;

import org.dataalgorithms.chap06.TimeSeriesData;

public class SortInMemory_MovingAverageMapperTest {
    @Test
    public void testMap() throws IOException, InterruptedException {
        SortInMemory_MovingAverageMapper mapper = new SortInMemory_MovingAverageMapper();
        SortInMemory_MovingAverageMapper.Context mockContext = Mockito.mock();

        LongWritable key = new LongWritable(1L); // meaningless
        Text value = new Text("GOOG,2004-11-04,184.70");

        mapper.map(key, value, mockContext);
        // TODO replace with timezone invariant representation
        Date date = DateUtil.getDate("2004-11-04");
        Text expectedKey = new Text("GOOG");

        TimeSeriesData expectedValue = new TimeSeriesData(date.getTime(), Double.parseDouble("184.70"));
        Mockito.verify(mockContext).write(expectedKey, expectedValue);
    }
}
