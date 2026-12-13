package org.dataalgorithms.chap11.projection.memorysort;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

import org.apache.hadoop.io.Text;
import edu.umd.cloud9.io.pair.PairOfLongInt;

import org.junit.Test;
import org.mockito.Mockito;

import org.dataalgorithms.util.DateUtil;

public class SortInMemoryProjectionReducerTest {
   @Test
   public void testReduce() throws IOException, InterruptedException {
       SortInMemoryProjectionReducer reducer = new SortInMemoryProjectionReducer();
       SortInMemoryProjectionReducer.Context mockContext = Mockito.mock();

       Text key = new Text("EY2I3D12PZ");
       // TODO here and in code under test replace with timezone invariant representation, for now test using same representation as used
        // avoid using DateUtil.getDateAsMilliSeconds as it is declared by author as throwing an Exception
       List<PairOfLongInt> values = List.of(new PairOfLongInt(DateUtil.getDate("2013-07-29").getTime(),28), new PairOfLongInt(DateUtil.getDate("2013-07-28").getTime(),46));
       reducer.reduce(key, values, mockContext);

       Mockito.verify(mockContext).write(null, new Text("EY2I3D12PZ,2013-07-28,46,2013-07-29,28"));
   }
}
