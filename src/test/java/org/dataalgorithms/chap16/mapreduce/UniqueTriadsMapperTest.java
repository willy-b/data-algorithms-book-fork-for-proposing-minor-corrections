package org.dataalgorithms.chap16.mapreduce;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;

import org.apache.hadoop.io.Text;

public class UniqueTriadsMapperTest {
    @Test
    public void testMap() throws IOException, InterruptedException {
        UniqueTriadsMapper mapper = new UniqueTriadsMapper();
        UniqueTriadsMapper.Context mockContext = Mockito.mock();

        Text key = new Text("2,3,1");
        Text value = new Text("");
        mapper.map(key, value, mockContext);
        Mockito.verify(mockContext).write(new Text("1,2,3"), new Text(""));
    }
}
