package org.dataalgorithms.chap12.mapreduce;

import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.Reducer.Context;

import org.apache.commons.lang.StringUtils;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.fs.Path;

import java.lang.Math;
import java.util.Random;
import java.util.List;
import java.util.ArrayList;
import java.io.IOException;

import org.apache.log4j.Logger;

// WARNING: File in progress, do not use
public class ReservoirSamplerReducer extends Reducer<NullWritable, ReservoirMapResult, NullWritable, Text> {
    private static final Logger THE_LOGGER = Logger.getLogger(ReservoirSamplerReducer.class);

    private int k = 3; // default
    private int totalCount = 0;
    private Random random;

    List<ReservoirMapResult> partitionSamples = new ArrayList<>();
    List<List<Text>> partitionSamplesNoReplacement = new ArrayList<>();

    @Override
    protected void setup(Context context) throws IOException,
                                                 InterruptedException {
        this.k = context.getConfiguration().getInt("k", 3); // default is to sample 3 rows
        this.random = new Random();
    }

    // OK we have to combine samples taken with uniform probability from different partitions of the whole dataset.
    // Suppose K=1 for a moment; so we have 1 sample per partition, and we want to choose just K=1 sample for the whole dataset such that it was chosen with uniform probability from the whole dataset;
    // then for total data of size N,
    // with N_p/N probability, select a sample from partition p (with size N_p),
    // within partition p, select that sample which had been chosen with probability 1/N_p from that partition
    // thus the probability of that datapoint is (N_p/N)*(1/N_p) = (1/N) overall which is what we want..
    // We do the same but k times for the k samples (let us simplify by considering N ~ N-1 ~ ... N-k because N >> k, N >> 1). The formula becomes: 
    // (N_p/N)*(1/N_p)*(1/k) = (1/N)*(1/k) that in a given sample of the k that datapoint was chosen in the first round,
    // (N_p/N)*(1/N_p)*(1/(k-1)) = (1/N)*(1/(k-1)) that in a given sample of the k that datapoint was chosen in the second round, ...
    // = (1/(N^k k!))
    // but recall there are k! different orders that those elements could have been chosen and resulted in the same sample set, so we get
    // = (1/(N^k k!)) * k! = (1/N^k) = (1/N)^k
    // which is what we expect for selecting a sample of size k with uniform probability.
    @Override
    public void reduce(NullWritable key, Iterable<ReservoirMapResult> values, Context context) throws IOException, InterruptedException {
        for (ReservoirMapResult result : values) {
            totalCount += result.getSourceDataSize();
            partitionSamples.add(result);
            partitionSamplesNoReplacement.add(result.sample);
        }
        //THE_LOGGER.info("Reducer totalCount: " + totalCount);

       List<Text> sampleList = new ArrayList<>();
       for (int i = 0; i < this.k; i++) {
           int countSoFar = 0;
           int targetCount = (int)Math.round(Math.random() * totalCount);
           int partitionIndex = 0;
           for (; partitionIndex < this.partitionSamples.size(); partitionIndex++) {
               if (countSoFar + this.partitionSamples.get(partitionIndex).getSourceDataSize() >= targetCount) {
                   //THE_LOGGER.info("Reducer sampling from partition " + partitionIndex);
                   break;
               }
               countSoFar += this.partitionSamples.get(partitionIndex).getSourceDataSize();
           }
           int removeIndex = this.random.nextInt(this.partitionSamplesNoReplacement.get(partitionIndex).size());
           Text sample = this.partitionSamplesNoReplacement.get(partitionIndex).remove(removeIndex);
           //THE_LOGGER.info("Reducer adding " + sample + " as a sample");
           sampleList.add(sample);
       }
       for (Text sample : sampleList) {
           context.write(NullWritable.get(), sample);
       }
    }
}    
