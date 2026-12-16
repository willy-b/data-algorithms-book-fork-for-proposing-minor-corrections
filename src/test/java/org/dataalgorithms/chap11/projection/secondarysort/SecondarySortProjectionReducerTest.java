package org.dataalgorithms.chap11.projection.secondarysort;

import java.io.IOException;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapred.OutputCollector;
import org.apache.hadoop.mapred.Reducer;
import org.apache.hadoop.mapred.Reporter;
import edu.umd.cloud9.io.pair.PairOfLongInt;
import org.dataalgorithms.util.DateUtil;

import java.util.List;
import java.util.Iterator;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;

public class SecondarySortProjectionReducerTest {
    @Test
    public void testReduce() throws IOException {
        SecondarySortProjectionReducer reducer = new SecondarySortProjectionReducer();
        Reporter unusedReporter = Mockito.mock();
        OutputCollector mockOutputCollector = Mockito.mock();

        // todo - replace use here and in code under test of a timezone sensitive representation of a date
         CompositeKey key = new CompositeKey("EY2I3D12PZ", DateUtil.getDate("2013-07-29").getTime(), "1382705171");
         Iterator<PairOfLongInt> values = List.of(
                                                  // this class does not do the sorting, happens ahead of this 
                                                  // when SecondarySortProjectionDriver sets the setOutputKeyComparatorClass ( https://github.com/mahmoudparsian/data-algorithms-book/blob/37d07576ba56c0f94cf69842ae3cb82108178d73/src/main/java/org/dataalgorithms/chap11/projection/secondarysort/SecondarySortProjectionDriver.java#L76 )
                                                  // so must pass in the values sorted here
                                                  new PairOfLongInt(DateUtil.getDate("2013-07-28").getTime(), 49),
                                                  new PairOfLongInt(DateUtil.getDate("2013-07-29").getTime(), 28)
                                              ).iterator();
        reducer.reduce(key, values, mockOutputCollector, unusedReporter);

        Mockito.verify(mockOutputCollector).collect(null, new Text("EY2I3D12PZ,2013-07-28,49,2013-07-29,28"));
    }
}
