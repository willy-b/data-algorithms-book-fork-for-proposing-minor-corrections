package org.dataalgorithms.chap11.statemodel;

import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

import java.io.IOException;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;

public class CustomerTransactionsToMarkovStateMapperTest {
    @Test
    public void testMap() throws IOException, InterruptedException {
        CustomerTransactionsToMarkovStateMapper mapper = new CustomerTransactionsToMarkovStateMapper();
        CustomerTransactionsToMarkovStateMapper.Context mockContext = Mockito.mock();

        LongWritable irrelevantKey = new LongWritable(1L);
        Text value = new Text("EY2I3D12PZ,2013-07-28,49,2013-07-29,28");
        mapper.map(irrelevantKey, value, mockContext);

        // Erratum: The book shows these code conditions but inconsistently describes them as if priorAmount and amount were reversed
        // E.g. "L" is described as indicating the current amount is less than the prior amount ("Amount spent compared to previous transaction" "L: Significantly less than"); see https://archive.org/details/dataalgorithms0000pars/page/268/mode/2up p268 Table 11-4 and compare to this code at p270, Example 11-3; Keeping the code as it is in most of the examples and p270 but noting the inconsistency. 
        // As long as the meanings of the states are understood by the model users, both versions are acceptable.
        Mockito.verify(mockContext).write(NullWritable.get(), new Text("EY2I3D12PZ,SG"));
    }
}
