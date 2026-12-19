package org.dataalgorithms.chap12.mapreduce;

import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Mapper.Context;

import org.apache.commons.lang.StringUtils;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.fs.Path;

import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import java.io.IOException;
import java.util.List;

import org.apache.log4j.Logger;

// WARNING: File in progress, do not use
public class KMeansMapper extends Mapper<LongWritable, Text, KMeansVector, KMeansVector> {
    private static final Logger THE_LOGGER = Logger.getLogger(KMeansMapper.class);
    List<KMeansVector> centroids = null;

    @Override
    protected void setup(Context context) throws IOException,
                                                 InterruptedException {
        String centroidsWorkingPathString = context.getConfiguration().get("centroidsWorkingPath");
        this.centroids = KMeansUtil.readCentroidsFromWorkingPath(new Path(centroidsWorkingPathString));
    }

    public void map(LongWritable key, Text value, Context context) throws IOException,
                                                                          InterruptedException {

        // see e.g. data/chap12/points.txt
        /*
          1.0 1.0
          1.5 2.0
          ...
        */
        String[] tokens = StringUtils.split(value.toString(), " ");

        KMeansVector valueVector = new KMeansVector(Arrays.stream(tokens).map(s -> Double.valueOf(s)).collect(Collectors.toList()));
        //THE_LOGGER.info("from \"" + value.toString() + "\" read in " + valueVector);

        double nearestDistance = Double.MAX_VALUE;
        KMeansVector nearest = null;
        for (KMeansVector centroid : this.centroids) {
            double distance = KMeansUtil.EuclideanDistance.calculateDistance(centroid, valueVector);
            if (nearest == null || nearestDistance > distance) {
                nearestDistance = distance;
                nearest = centroid;
            }
        }
        context.write(nearest, valueVector);
    }
}
