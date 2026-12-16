package org.dataalgorithms.chap11.projection.secondarysort;

import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

import java.io.IOException;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import edu.umd.cloud9.io.pair.PairOfLongInt;

import org.dataalgorithms.util.DateUtil;

import org.apache.hadoop.mapred.OutputCollector;
import org.apache.hadoop.mapred.Reporter;

public class SecondarySortProjectionMapperTest {
    @Test
    public void testMap() throws IOException {
        SecondarySortProjectionMapper mapper = new SecondarySortProjectionMapper();
        OutputCollector mockOutputCollector = Mockito.mock();
        Reporter unusedReporter = Mockito.mock();

        LongWritable irrelevantKey = new LongWritable(1L);
        Text value = new Text("EY2I3D12PZ,1382705171,2013-07-29,28");

        mapper.map(irrelevantKey, value, mockOutputCollector, unusedReporter);
        
        Mockito.verify(mockOutputCollector).collect(
                                                    // todo - replace use here and in code under test of a timezone sensitive representation of a date
                                                    new CompositeKey("EY2I3D12PZ",DateUtil.getDate("2013-07-29").getTime(), "1382705171"),
                                                    new PairOfLongInt(DateUtil.getDate("2013-07-29").getTime(), 28));
    }
}
