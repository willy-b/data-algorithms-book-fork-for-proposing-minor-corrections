package org.dataalgorithms.chap11.statemodel;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

import java.io.IOException;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import edu.umd.cloud9.io.pair.PairOfStrings;

import java.io.IOException;

public class MarkovStateTransitionModelMapperTest {
    @Test
    public void testMap() throws IOException, InterruptedException {
        MarkovStateTransitionModelMapper mapper = new MarkovStateTransitionModelMapper();
        MarkovStateTransitionModelMapper.Context mockContext = Mockito.mock();

        LongWritable irrelevantKey = new LongWritable(1L);
        Text value = new Text("01YW3O1T38,MG,ML,MG,ML,SG,SL,SG,SL,SG,SL");
        /*
          MG,ML x 2
          ML,MG
          ML,SG
          SG,SL x 3
          SL,SG x 2
         */

        mapper.map(irrelevantKey, value, mockContext);
        Mockito.verify(mockContext, Mockito.times(2)).write(new PairOfStrings("MG", "ML"), new IntWritable(1));
        Mockito.verify(mockContext).write(new PairOfStrings("ML", "MG"), new IntWritable(1));
        Mockito.verify(mockContext).write(new PairOfStrings("ML", "SG"), new IntWritable(1));
        Mockito.verify(mockContext, Mockito.times(3)).write(new PairOfStrings("SG", "SL"), new IntWritable(1));
        Mockito.verify(mockContext, Mockito.times(2)).write(new PairOfStrings("SL", "SG"), new IntWritable(1));
    }
}
