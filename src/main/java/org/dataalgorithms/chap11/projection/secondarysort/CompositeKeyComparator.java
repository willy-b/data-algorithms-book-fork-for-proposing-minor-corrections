package org.dataalgorithms.chap11.projection.secondarysort;

import org.apache.hadoop.io.WritableComparable;
import org.apache.hadoop.io.WritableComparator;

/**
 * CompositeKeyComparator
 * 
 * The purpose of this class is to enable comparison of two CompositeKey(s).
 * 
 *  
 * @author Mahmoud Parsian
 *
 */
public class CompositeKeyComparator extends WritableComparator {

	protected CompositeKeyComparator() {
		super(CompositeKey.class, true);
	}

	@Override
	public int compare(WritableComparable w1, WritableComparable w2) {
		CompositeKey key1 = (CompositeKey) w1;
		CompositeKey key2 = (CompositeKey) w2;

		int comparison = key1.getCustomerID().compareTo(key2.getCustomerID());
                if (comparison != 0) { return comparison; }
		comparison = Long.valueOf(key1.getTimestamp()).compareTo(key2.getTimestamp()); // ties are very possible with timestamps as it only has date resolutiong
		if (comparison != 0) { return comparison; }
		return key1.getTransactionID().compareTo(key2.getTransactionID());
	}
}
