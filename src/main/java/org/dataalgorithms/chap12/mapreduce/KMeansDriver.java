package org.dataalgorithms.chap12.mapreduce;

import org.apache.hadoop.conf.Configured;
import org.apache.hadoop.fs.Path;

import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.fs.FSDataInputStream;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileStatus;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.FileUtil;
import org.apache.hadoop.util.Tool;
import org.apache.hadoop.util.ToolRunner;
import org.apache.log4j.Logger;
import org.apache.commons.lang.StringUtils;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.dataalgorithms.util.InputOutputUtil;

import java.util.List;

public class KMeansDriver extends Configured implements Tool {
    private static final Logger THE_LOGGER = Logger.getLogger(KMeansDriver.class);
    private static final String INIT_JOB_OUTPUT_PATH_SUFFIX = "_choose_init_centroids_temp";
    private static final int MAX_ITERATIONS = 100;

    public static void main(String[] args) throws Exception {
        if (args.length != 4) {
            THE_LOGGER.error("Usage: KMeansDriver <k> <delta> <input> <output>");
            System.exit(1);
        }

        // read in k
        int k = Integer.parseInt(args[0]);

        // read in delta
        double delta = Double.parseDouble(args[1]);

        // read in input path
        String inputPathString = args[2];
        Path inputPath = new Path(inputPathString);
        String workingCentroidPathString = args[3] + "_workingCentroids";
        Path workingCentroidPath = new Path(workingCentroidPathString);
        Path outputPath = new Path(args[3]);

        // read data from HDFS and pick random points as centroids
        // run ChooseRandomInitialCentroidsJob,
        // read out the file it saves in HDFS
        int iteration = 0;
        chooseAndSaveRandomInitialCentroidsToWorkingPath(k, inputPathString, workingCentroidPathString+iteration);
        List<KMeansVector> centroids = KMeansUtil.readCentroidsFromWorkingPath(new Path(workingCentroidPathString+iteration));

        while (true) {
            args = new String[]{args[0],inputPathString,workingCentroidPathString,""+(iteration++)};

            // run one iteration of the kmeans
            int statusCode = ToolRunner.run(new KMeansDriver(), args);
            if (statusCode != 0) {
                throw new RuntimeException("KMeansDriver failed at iteration " + iteration);
            }

            // read out centroids from HDFS
            List<KMeansVector> newCentroids = KMeansUtil.readCentroidsFromWorkingPath(new Path(workingCentroidPathString+iteration));

            double measuredDelta = computeCentroidChange(centroids, newCentroids);
            THE_LOGGER.info("centroid change: " + measuredDelta);
            centroids = newCentroids;
            if (measuredDelta <= delta || iteration > MAX_ITERATIONS) {
                break;
            }
        }

        centroids = KMeansUtil.readCentroidsFromWorkingPath(new Path(workingCentroidPathString+iteration));
        THE_LOGGER.info("Cluster centers:\n(may vary across runs due to random initialization and ambiguity of underlying data, run multiple times to check for stability and variety of solutions)");
        for (KMeansVector v : centroids) {
            THE_LOGGER.info(v);
        }

        // copy final working centroid path for the last iteration to the designated user-provided output path
        try {
            Configuration configuration = new Configuration();
            FileSystem fs = FileSystem.get(configuration);
            FileUtil.copy(fs, new Path(workingCentroidPathString+iteration), fs, outputPath, false, true, configuration);
        } catch (Exception e) {
            throw new RuntimeException("Could not copy the final output from the intermediate folder " + (workingCentroidPathString+iteration) + " to the HDFS: " + e.getMessage());
        }
    }

    static double computeCentroidChange(List<KMeansVector> centroids, List<KMeansVector>  newCentroids) {
        double delta = 0.0;
        for (int i = 0; i < centroids.size(); i++) {
            KMeansVector kmc = centroids.get(i);
            KMeansVector kmcNew = newCentroids.get(i);
            delta += KMeansUtil.EuclideanDistance.calculateDistance(kmc, kmcNew);
        }
        return delta;
    }

    static protected void chooseAndSaveRandomInitialCentroidsToWorkingPath(int k, String inputPath, String workingPath) throws Exception {
        int resultCode = ToolRunner.run(new ChooseRandomInitialCentroidsJob(), new String[]{k+"", inputPath, workingPath});
        if (resultCode != 0) {
            throw new RuntimeException("Unable to choose random initial centroids, a pre-requisite for the KMeansDriver, aborting!");
        }
    }

    @Override
    public int run(String[] args)  throws Exception {
        // delta is not needed here and the k argument doesn't need to be read in here because it is implied by the row count in the centroid file (it was needed earlier before we generated a centroid file)
        Path inputPath = new Path(args[1]);
        int iteration = Integer.parseInt(args[3]);
        Job job = new Job(getConf());
        job.setJobName("KMeansDriverIteration" + iteration);
        job.getConfiguration().set("centroidsWorkingPath", args[2] + (iteration));
        Path workingCentroidPathOutput = new Path(args[2] + (iteration+1));
        FileInputFormat.addInputPath(job, inputPath);
        FileOutputFormat.setOutputPath(job, workingCentroidPathOutput);

        job.setMapperClass(KMeansMapper.class);
        job.setReducerClass(KMeansReducer.class);
        job.setMapOutputKeyClass(KMeansVector.class);
        job.setOutputValueClass(KMeansVector.class);
        boolean status = job.waitForCompletion(true);
        return status ? 0 : 1;
    }
}
