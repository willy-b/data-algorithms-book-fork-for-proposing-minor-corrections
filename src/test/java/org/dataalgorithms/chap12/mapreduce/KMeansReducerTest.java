package org.dataalgorithms.chap12.mapreduce;

import org.apache.commons.lang.StringUtils;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.fs.Path;

import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import java.io.IOException;
import java.util.List;

import org.junit.Test;
import org.mockito.Mockito;
import org.apache.hadoop.io.NullWritable;

public class KMeansReducerTest {
    @Test
    public void testReducer() throws IOException, InterruptedException {
        KMeansReducer reducer = new KMeansReducer();
        KMeansReducer.Context mockContext = Mockito.mock();

        reducer.reduce(new KMeansVector(List.of(1.0, 1.0)), List.of(
                                                                    new KMeansVector(List.of(0.0, 0.0)),
                                                                    new KMeansVector(List.of(1.0, 1.0))
                                                                    ), mockContext);
        Mockito.verify(mockContext).write(NullWritable.get(), new KMeansVector(List.of(0.5, 0.5)));
    }
}
