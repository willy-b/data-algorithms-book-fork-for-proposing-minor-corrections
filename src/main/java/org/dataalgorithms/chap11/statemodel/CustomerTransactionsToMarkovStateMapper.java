package org.dataalgorithms.chap11.statemodel;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Mapper.Context;
import org.apache.commons.lang.StringUtils;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.Duration;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;
import java.io.IOException;

/**
 * The CustomerTransactionsToMarkovStateMapper
 * implements MapReduce's map() method to transform
 * the output of the MR projection step, either SecondarySortProjectionReducer or SortInMemoryProjectionReducer (<CustomerID><,><Date1>,<Amount1><,><Date2>,<Amount2><,><...><,><DateN>,<AmountN>),
 * to the input format needed by MarkovStateTransitionModelMapper
 * (<CustomerID><,><State1><,><State2><,>...<,><StateN>).
 *
 * This corresponds to STEP-5 in the Spark solution at
 * https://github.com/mahmoudparsian/data-algorithms-book/blob/37d07576ba56c0f94cf69842ae3cb82108178d73/src/main/java/org/dataalgorithms/chap11/spark/SparkMarkov.java#L44 .
 *
 * Note that in the real world, various laws and restrictions apply on identifiable customer data. Consult your legal/privacy team to determine if you should salt and hash customer IDs to make pseudonyms (or just deidentify) before saving for generating models (or deidentify/anonymize further), how long data should be retained, or if kept identifiable whether it needs to be shared with the user and an option provided for them to correct/delete data.
 * Financial transaction data usually has different requirements than other activity data (activity data usually being required to be manageable/deletable by the user or anonymized, whereas financial data may be required to be retained identifiable for 7 years in some cases).
 *
 * @author William Bruns
 */

public class CustomerTransactionsToMarkovStateMapper
    extends Mapper<LongWritable, Text, NullWritable, Text> {

    @Override
    public void map(LongWritable key, Text value, Context context) 
        throws IOException, InterruptedException {
        String[] tokens = StringUtils.split(value.toString(), ",");
        String customerID = tokens[0];

        List<String> stateSequence = toStateSequence(tokens);

        String output = customerID;
        if (stateSequence.size() > 0) {
            output += "," + stateSequence.stream().collect(Collectors.joining(","));
        }

        Text mapperValue = new Text(output);
        context.write(NullWritable.get(), mapperValue);
    }

    public List<String> toStateSequence(String[] tokens) {
        List<String> stateSequence = new ArrayList<>();

        // must be at minimum a customer ID + first pair + second pair
        if (tokens.length < 1 + 2 + 2) {
            return stateSequence;
        }

        String customerID = tokens[0];
        LocalDate priorDate = LocalDate.parse(tokens[1]);
        double priorAmount = Double.parseDouble(tokens[2]);
        for (int i = 1 + 1*2; i < tokens.length - 1; i += 2) {
            LocalDate date = LocalDate.parse(tokens[i]);
            double amount = Double.parseDouble(tokens[i+1]);

            long daysDiff = Duration.between(priorDate.atStartOfDay(), date.atStartOfDay()).toDays();
            String elapsedTimeCode = getElapsedTimeCode(daysDiff);
            String amountRangeCode = getAmountRangeCode((int)priorAmount, (int)amount);

            stateSequence.add(elapsedTimeCode + amountRangeCode);

            priorDate = date;
            priorAmount = amount;
        }

        return stateSequence;
    }

    // TODO factor out of here
    // and https://github.com/mahmoudparsian/data-algorithms-book/blob/37d07576ba56c0f94cf69842ae3cb82108178d73/src/main/java/org/dataalgorithms/chap11/spark/SparkMarkov.java#L85
    static String getElapsedTimeCode(long daysDiff) {
        if (daysDiff < 30) {
            return "S"; // small
        } else if (daysDiff < 60) {
            return "M"; // medium
        } else {
            return "L"; // large
        }
    }

    // TODO factor out of here
    // and https://github.com/mahmoudparsian/data-algorithms-book/blob/37d07576ba56c0f94cf69842ae3cb82108178d73/src/main/java/org/dataalgorithms/chap11/spark/SparkMarkov.java#L95
    // Erratum: The book shows these code conditions but inconsistently describes them as if priorAmount and amount were reversed
    // E.g. "L" is described as indicating the current amount is less than the prior amount ("Amount spent compared to previous transaction" "L: Significantly less than"); see https://archive.org/details/dataalgorithms0000pars/page/268/mode/2up p268 Table 11-4 and compare to this code at p270, Example 11-3; Keeping the code as it is in most of the examples and p270 but noting the inconsistency. 
    // As long as the meanings of the states are understood by the model users, both versions are acceptable.
    static String getAmountRangeCode(int priorAmount, int amount) {
        if (priorAmount < 0.9 * amount) {
            return "L"; // prior amount was significantly less than this amount
        } else if (priorAmount < 1.1 * amount) {
            return "E"; // more or less same
        } else {
            return "G"; // prior amount was significantly less than this amount
        }
    }
}
