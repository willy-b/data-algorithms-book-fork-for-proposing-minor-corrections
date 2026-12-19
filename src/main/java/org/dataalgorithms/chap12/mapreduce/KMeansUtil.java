package org.dataalgorithms.chap12.mapreduce;

import org.apache.commons.lang.StringUtils;

import org.apache.hadoop.fs.Path;
import org.apache.hadoop.fs.FSDataInputStream;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileStatus;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.conf.Configuration;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.apache.hadoop.fs.FileStatus;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import org.apache.log4j.Logger;

import org.dataalgorithms.util.InputOutputUtil;

// WARNING: File in progress, do not use
public class KMeansUtil {
    private static final Logger THE_LOGGER = Logger.getLogger(KMeansUtil.class);
    // TODO needs exception handling before compiling
    public static List<KMeansVector> readCentroidsFromWorkingPath(Path workingPath) {
        List<KMeansVector> centroids = new ArrayList<>();
        FSDataInputStream stream = null;
        BufferedReader reader = null;
        try {
            FileSystem fs = FileSystem.get(new Configuration());
            FileStatus[] stat = fs.listStatus(workingPath);
            for (int i = 0; i < stat.length; i++) {
                if (!stat[i].getPath().getName().startsWith("part")) {
                    continue;
                }
                stream = fs.open(stat[i].getPath());
                reader = new BufferedReader(new InputStreamReader(stream));
                String line;
                while ((line = reader.readLine()) != null) {
                    // line = <dim_1 double> <dim_2 double> ... <dim_D double>
                    //THE_LOGGER.info(line);
                    String[] tokens = StringUtils.split(line, " ");
                    centroids.add(new KMeansVector(Arrays.stream(tokens).map(it -> Double.valueOf(it)).collect(Collectors.toList())));
                }
            }
        } catch (Exception e) { // TODO narrow this exception handling
            // TODO add more handling
            throw new RuntimeException("Could not access the HDFS: " + e.getMessage());
        } finally {
            if (reader != null) {
                InputOutputUtil.close(reader);
            }
            if (stream != null) {
                InputOutputUtil.close(stream);
            }
        }
        return centroids;
    }
    static class EuclideanDistance {
        public static double calculateDistance(KMeansVector u, KMeansVector v) {
            if (u == null || v == null || u.size() != v.size()) {
                throw new RuntimeException("can only calculate distance between non-null vectors of the same size");
            }
            return Math.sqrt(IntStream.range(0, u.size()).mapToObj(idx -> (u.get(idx)-v.get(idx))*(u.get(idx)-v.get(idx))).mapToDouble(it -> it.doubleValue()).sum());
        }
    }
}
