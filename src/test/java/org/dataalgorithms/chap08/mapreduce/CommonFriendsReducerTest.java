package org.dataalgorithms.chap08.mapreduce;

import java.io.IOException;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.LongWritable;
import java.util.Map;
import java.util.HashMap;
import java.util.List;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class CommonFriendsReducerTest {
    @Test
    public void testAddFriends() {
        // Mapper received:
        // 100, 200 300 400 500 600
        // ...
        // 500, 100 300
        // Mapper emitted:
        // (100,500) (200,300,400,500,600)
        // ...
        // (100,500) (100,300)
        
        Map<String, Integer> friendCountMap = new HashMap<>();
        CommonFriendsReducer.addFriends(friendCountMap, "200,300,400,500,600");
        assertEquals(Map.of(
                            "200", 1,
                            "300", 1,
                            "400", 1,
                            "500", 1,
                            "600", 1
                            ), friendCountMap);
        CommonFriendsReducer.addFriends(friendCountMap, "100,300");
        assertEquals(Map.of(
                            "100", 1,
                            "200", 1,
                            "300", 2,
                            "400", 1,
                            "500", 1,
                            "600", 1
                            ), friendCountMap);
    }

    @Test
    public void testReduce() throws IOException, InterruptedException {
        CommonFriendsReducer reducer = new CommonFriendsReducer();
        CommonFriendsReducer.Context mockContext = Mockito.mock();
        // Mapper received:
        // 100, 200 300 400 500 600
        // ...
        // 500, 100 300
        // Mapper emitted:
        // (100,500) (200,300,400,500,600)
        // ...
        // (100,500) (100,300)
        Text key = new Text("100,500");
        List<Text> values = List.of(new Text("200,300,400,500,600"), new Text("100,300"));
        reducer.reduce(key, values, mockContext);

        Mockito.verify(mockContext).write(key, new Text("[300]"));
    }
}
