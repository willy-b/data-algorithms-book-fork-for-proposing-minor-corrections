package org.dataalgorithms.chap24.mapreduce;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.LongWritable;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class BasePartitionerTest {
    @Test
    public void getPartitionWithWrongPartitionNumber() {
        BasePartitioner<Text, LongWritable> bp = new BasePartitioner<>();
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> {
                Text keyA = new Text("A");
                LongWritable value = new LongWritable(1L);
                bp.getPartition(keyA, value, 4);
            });
        assertEquals("This partitioner is intended specifically for use with 5 reduce tasks.", iae.getMessage());
    }

    @Test
    public void getPartitionTest() {
        Text keyA = new Text("A");
        Text keyT = new Text("T");
        Text keyC = new Text("C");
        Text keyG = new Text("G");

        Text keya = new Text("a");
        Text keyt = new Text("t");
        Text keyc = new Text("c");
        Text keyg = new Text("g");

        LongWritable value = new LongWritable(1L);

        BasePartitioner<Text, LongWritable> bp = new BasePartitioner<>();

        assertEquals(0, bp.getPartition(keyA, value, 5));
        assertEquals(1, bp.getPartition(keyC, value, 5));
        assertEquals(3, bp.getPartition(keyT, value, 5));
        assertEquals(2, bp.getPartition(keyG, value, 5));
        assertEquals(0, bp.getPartition(keya, value, 5));
        assertEquals(1, bp.getPartition(keyc, value, 5));
        assertEquals(3, bp.getPartition(keyt, value, 5));
        assertEquals(2, bp.getPartition(keyg, value, 5));
        assertEquals(4, bp.getPartition(new Text("N"), value, 5));
        assertEquals(4, bp.getPartition(new Text("?"), value, 5));
    }
}
