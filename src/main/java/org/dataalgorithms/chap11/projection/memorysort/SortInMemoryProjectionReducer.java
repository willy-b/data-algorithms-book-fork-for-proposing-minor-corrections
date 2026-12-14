package org.dataalgorithms.chap11.projection.memorysort;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.Reducer.Context;
import edu.umd.cloud9.io.pair.PairOfLongInt;

import org.dataalgorithms.util.DateUtil;

/**
 *
 * This class, SortInMemoryProjectionReducer, implements the 
 * reduce() function for projecting customer transaction data
 * by using in memory sort (without secondary sort design pattern).
 *
 * 
 * Note that data arrive to reducer, which are NOT sorted.
 * We have to do in memory sort before emitting final output.
 * 
 * @author Mahmoud Parsian
 */
public class SortInMemoryProjectionReducer 
   extends Reducer<Text, PairOfLongInt, Text, Text> {

	public void reduce(Text key, Iterable<PairOfLongInt> values, Context context)	
		throws IOException, InterruptedException {

		// build the unsorted list of timeseries
		List<PairOfLongInt> list = new ArrayList<PairOfLongInt>();
		for (PairOfLongInt pair : values) {
			PairOfLongInt copy = pair.clone();
			list.add(copy);
		} 
		
		// sort the projected data
        Collections.sort(list);
        
        // builder will generate: 
        //   CustomerID,Date1,Amount1,Date2,Amount2,...,DateN,AmountN
        //      where Date1 <= Date2 <= ... <= DateN
        StringBuilder builder = new StringBuilder();
        // key is a Text here, ok to use a plain toString() (unlike in SecondarySortProjectionReducer which uses a CompositeKey)
        builder.append(key.toString());
        // (A note re: CustomerIDs in analytics: pseudonymization, anonymization are often required with real world data (consult your privacy/legal team; if not pseudonymized/anonymized, may be subject to short retention period requirements or surfacing to the user for deletion/correction requests)
        // and purchase transaction histories are often subject to different privacy constraints than other types of logs (e.g. activity logs) (indeed, financial transactions are sometimes required to be retained in identifiable form for 7 years for some institutions))
		for (PairOfLongInt pair : list) {
        	builder.append(",");
			long timestamp = pair.getLeftElement(); // date as milliseconds
			String date = DateUtil.getDateAsString(timestamp);
			builder.append(date); // date
			builder.append(",");
			builder.append(pair.getRightElement()); // amount
		} 
		
        context.write(null, new Text(builder.toString()));
	} // reduce

}
