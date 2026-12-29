package org.dataalgorithms.chap12.mapreduce;

import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Mapper.Context;

import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.fs.Path;

import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.Random;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.io.IOException;

import org.apache.log4j.Logger;

public class ReservoirSamplerMapper extends Mapper<LongWritable, Text, NullWritable, ReservoirMapResult> {

    private static final Logger THE_LOGGER = Logger.getLogger(ReservoirSamplerMapper.class);

    protected int k = 3; // default
    protected String[] sample;
    protected Random random;
    private int count = 0;

    @Override
    protected void setup(Context context) throws IOException,
                                                 InterruptedException {
        this.k = context.getConfiguration().getInt("k", 3); // default is to sample 3 rows
        this.sample = new String[k];
        this.random = new Random();
    }

    @Override
    public void map(LongWritable key, Text value, Context context) {
        if (value == null) {
            return;
        }
        // https://en.wikipedia.org/w/index.php?title=Reservoir_sampling&oldid=1389261252
        if (this.count < this.k) {
            //THE_LOGGER.info("Inserting " + value.toString() + " at position " + this.count);
            this.sample[this.count++] = value.toString();
            return;
        }

        // k/N probability we keep the sample, why we keep passing the increasing count to nextInt (denominator)
        int idx = this.random.nextInt((this.count++) + 1);
        if (idx < this.k) {
            //THE_LOGGER.info("Inserting " + value.toString() + " at position " + idx + " (randomly drew an index < k)");
            this.sample[idx] = value.toString();
        }
    }

   @Override
   protected void cleanup(Context context) throws IOException, InterruptedException {
       List<Text> sampleList = new ArrayList<>();
       for (int i = 0; i < this.k; i++) {
           sampleList.add(new Text(this.sample[i]));
       }
       //THE_LOGGER.info("Mapper - sampleList: " + sampleList);
       context.write(NullWritable.get(), new ReservoirMapResult(this.count, sampleList));
   }
}
