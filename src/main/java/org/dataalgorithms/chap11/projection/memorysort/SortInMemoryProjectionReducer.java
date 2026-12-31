package org.dataalgorithms.chap11.projection.memorysort;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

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
   extends Reducer<Text, Text, Text, Text> {
	public void reduce(Text key, Iterable<Text> values, Context context)	
		throws IOException, InterruptedException {

		// build the unsorted list of timeseries
		List<SortableValue> list = new ArrayList<SortableValue>();
		for (Text tuple : values) {
		        String[] parts = tuple.toString().split(",");
			list.add(new SortableValue(Long.parseLong(parts[0]),Integer.parseInt(parts[1]),parts[2]));
		} 
		
		// sort the projected data
		// all of these data are for one customer (in reducer)
		// tiebreak for transactions for the same customer on the same day using transaction id to have a consistent sort order
		Collections.sort(list, new Comparator<SortableValue>() {
			public int compare(SortableValue a, SortableValue b) {
			    int c = a.getDateTimestamp().compareTo(b.getDateTimestamp());
			    if (c != 0) { return c; }
			    return a.getTransactionId().compareTo(b.getTransactionId());
			}
		    });

        // builder will generate: 
        //   CustomerID,Date1,Amount1,Date2,Amount2,...,DateN,AmountN
        //      where Date1 <= Date2 <= ... <= DateN
        StringBuilder builder = new StringBuilder();
        // key is a Text here, ok to use a plain toString() (unlike in SecondarySortProjectionReducer which uses a CompositeKey)
        builder.append(key.toString());
        // (A note re: CustomerIDs in analytics: pseudonymization, anonymization are often required with real world data (consult your privacy/legal team; if not pseudonymized/anonymized, may be subject to short retention period requirements or surfacing to the user for deletion/correction requests)
        // and purchase transaction histories are often subject to different privacy constraints than other types of logs (e.g. activity logs) (indeed, financial transactions are sometimes required to be retained in identifiable form for 7 years for some institutions))
		for (SortableValue value : list) {
        	builder.append(",");
		        long timestamp = value.getDateTimestamp(); // date as milliseconds
			String date = DateUtil.getDateAsString(timestamp);
			builder.append(date); // date
			builder.append(",");
			builder.append(value.getAmount()); // amount
		} 
		
        context.write(null, new Text(builder.toString()));
	} // reduce
}

// in modern Java should be a record class, but keeping old style here.
class SortableValue {
    Long dateTimestamp;
    Integer amount;
    String transactionId;

    public SortableValue(Long dateTimestamp, Integer amount, String transactionId) {
	this.dateTimestamp = dateTimestamp;
	this.amount = amount;
	this.transactionId = transactionId;
    }

    public Long getDateTimestamp() {
	return this.dateTimestamp;
    }
    public Integer getAmount() {
	return this.amount;
    }
    public String getTransactionId() {
	return this.transactionId;
    }
}
