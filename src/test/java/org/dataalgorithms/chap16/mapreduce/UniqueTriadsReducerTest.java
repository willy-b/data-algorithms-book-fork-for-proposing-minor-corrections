package org.dataalgorithms.chap16.mapreduce;

import java.io.IOException;
import org.apache.hadoop.io.Text;

import org.junit.Test;
import org.mockito.Mockito;
import java.util.List;

public class UniqueTriadsReducerTest {
    @Test
    public void testReduce() throws IOException, InterruptedException {
        UniqueTriadsReducer reducer = new UniqueTriadsReducer();
        UniqueTriadsReducer.Context mockContext = Mockito.mock();

        Text key = new Text("1,2,3");
        List<Text> values = List.of(new Text(""), new Text(""));
        reducer.reduce(key, values, mockContext);
        Mockito.verify(mockContext).write(key, null);
    }
}
