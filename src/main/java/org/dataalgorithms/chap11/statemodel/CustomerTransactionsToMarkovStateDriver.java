package org.dataalgorithms.chap11.statemodel;

import java.io.IOException;

import org.apache.hadoop.conf.Configured;
import org.apache.hadoop.util.Tool;
import org.apache.hadoop.util.ToolRunner;

import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;

import org.dataalgorithms.util.HadoopUtil;
import org.apache.hadoop.fs.Path;

import org.apache.log4j.Logger;
import java.io.IOException;


public class CustomerTransactionsToMarkovStateDriver
    extends Configured implements Tool {

    private static Logger THE_LOGGER = Logger.getLogger(CustomerTransactionsToMarkovStateDriver.class);

    @Override
    public int run(String[] args) throws IOException, InterruptedException, ClassNotFoundException {
        Job job = new Job(getConf());
        job.setJobName("CustomerTransactionsToMarkovStateDriver");
        HadoopUtil.addJarsToDistributedCache(job, "/lib/");

        FileInputFormat.addInputPath(job, new Path(args[0]));
        FileOutputFormat.setOutputPath(job, new Path(args[1]));        

        job.setMapperClass(CustomerTransactionsToMarkovStateMapper.class);
        job.setMapOutputKeyClass(NullWritable.class);
        job.setMapOutputValueClass(Text.class);

        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(Text.class);

        int status =  job.waitForCompletion(true) ? 0 : 1;
        return status;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            THE_LOGGER.error("Usage: CustomerTransactionsToMarkovStateDriver <input-path> <output-path>");
            System.exit(1);
        }
        int statusCode = ToolRunner.run(new CustomerTransactionsToMarkovStateDriver(), args);
        System.exit(statusCode);
    }
}
