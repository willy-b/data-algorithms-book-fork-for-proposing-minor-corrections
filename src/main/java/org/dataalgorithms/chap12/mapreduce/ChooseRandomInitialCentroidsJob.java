package org.dataalgorithms.chap12.mapreduce;

import org.apache.hadoop.conf.Configured;
import org.apache.hadoop.fs.Path;

import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.TextOutputFormat;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.util.Tool;
import org.apache.hadoop.util.ToolRunner;
import org.dataalgorithms.util.HadoopUtil;

import java.io.IOException;

import org.apache.log4j.Logger;

public class ChooseRandomInitialCentroidsJob extends Configured implements Tool {
    private static final Logger THE_LOGGER = Logger.getLogger(ChooseRandomInitialCentroidsJob.class);

    public static void main(String[] args) throws Exception {
        int returnStatus = ToolRunner.run(new ChooseRandomInitialCentroidsJob(), args);
        if (returnStatus != 0) {
            THE_LOGGER.error("Job exited abnormally, please check the logs.");
        }
        System.exit(returnStatus);
    }

    @Override
    public int run(String[] args) throws IOException, InterruptedException, ClassNotFoundException {
        if (args.length != 3) {
            THE_LOGGER.error("Usage: ChooseRandomInitialCentroidsJob <k> <input> <output>");
            System.exit(1);
        }
        
        // read in k
        int k = Integer.parseInt(args[0]);

        Path inputPath = new Path(args[1]);
        String workingCentroidPathString = args[2];
        Path workingCentroidPath = new Path(workingCentroidPathString);

        Job job = new Job(getConf());
        HadoopUtil.addJarsToDistributedCache(job, "/lib/");
        job.setJobName("ChooseAndSaveRandomInitialCentroidsJob");
        job.setInputFormatClass(TextInputFormat.class);
        job.setOutputFormatClass(TextOutputFormat.class);
        FileInputFormat.addInputPath(job, inputPath);
        FileOutputFormat.setOutputPath(job, workingCentroidPath);
        job.getConfiguration().setInt("k", k);

        // https://en.wikipedia.org/wiki/Reservoir_sampling
        job.setMapperClass(ReservoirSamplerMapper.class);
        job.setReducerClass(ReservoirSamplerReducer.class);
        job.setNumReduceTasks(1);

        job.setMapOutputKeyClass(NullWritable.class);
        job.setMapOutputValueClass(ReservoirMapResult.class);

        job.setOutputKeyClass(NullWritable.class);
        job.setOutputValueClass(Text.class);

        boolean status = job.waitForCompletion(true);
        return status ? 0 : 1;
    }
}
