package org.dataalgorithms.chap08.mapreduce;

import java.io.IOException;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.LongWritable;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class CommonFriendsMapperTest {
    @Test
    public void testGetFriends() {
        // input: 100 200 300 400 500
        assertEquals("200,300,400,500",
                     CommonFriendsMapper.getFriends(new String[]{"100","200","300","400","500"})
                     );
    }

    @Test
    public void testGetFriendsTooFew() {
        assertEquals("",
                     CommonFriendsMapper.getFriends(new String[]{"100"})
                     );
        // there is no point outputting a friends set for a user with only one friend 
        // as they will not share common other friends with them, so the current code omits the length 2 case
        assertEquals("",
                     CommonFriendsMapper.getFriends(new String[]{"100", "200"})
                     );
    }

    @Test
    public void testBuildSortedKey() {
        assertEquals("100,200", CommonFriendsMapper.buildSortedKey("200", "100"));
        assertEquals("100,200", CommonFriendsMapper.buildSortedKey("100", "200"));
        assertEquals("100,100", CommonFriendsMapper.buildSortedKey("100", "100"));
    }

    @Test
    public void testMap() throws IOException, InterruptedException {
        CommonFriendsMapper mapper = new CommonFriendsMapper();
        CommonFriendsMapper.Context mockContext = Mockito.mock();

        LongWritable irrelevantKey = new LongWritable(1L);
        mapper.map(irrelevantKey, new Text("300 200 100 400 500"), mockContext);

        // key is sorted but value is not
        Mockito.verify(mockContext).write(new Text("200,300"), new Text("200,100,400,500"));
        Mockito.verify(mockContext).write(new Text("100,300"), new Text("200,100,400,500"));
        Mockito.verify(mockContext).write(new Text("300,400"), new Text("200,100,400,500"));
        Mockito.verify(mockContext).write(new Text("300,500"), new Text("200,100,400,500"));
    }
}


