package org.dataalgorithms.chap12.mapreduce;

import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.Reducer.Context;
import org.apache.hadoop.io.NullWritable;

import org.apache.log4j.Logger;

import org.apache.hadoop.fs.Path;

import java.io.IOException;
import java.util.List;

// WARNING: File in progress, do not use
public class KMeansReducer extends Reducer<KMeansVector, KMeansVector, NullWritable, KMeansVector> {
    private static final Logger THE_LOGGER = Logger.getLogger(KMeansReducer.class);
    List<KMeansVector> centroids = null;

    @Override
    protected void setup(Context context) throws IOException,
                                                 InterruptedException {
        String centroidsWorkingPathString = context.getConfiguration().get("centroidsWorkingPath");
        this.centroids = KMeansUtil.readCentroidsFromWorkingPath(new Path(centroidsWorkingPathString));
    }

    @Override
    public void reduce(KMeansVector centroid, Iterable<KMeansVector> values, Context context) throws IOException,
                                                                                                       InterruptedException {
        if (values == null || !values.iterator().hasNext()) {
            return;
        }
        int d;
        KMeansVector newCenter = null;
        int nvalues = 0;
        for (KMeansVector v : values) {
            nvalues++;
            if (newCenter == null) {
                d = v.size();
                newCenter = KMeansVector.zeroVector(d);
            }
            //THE_LOGGER.info("reducer, adding vector: " + v + " to " + newCenter);
            newCenter.plusequal(v);
        }
        newCenter.divideequal(nvalues);

        context.write(NullWritable.get(), newCenter);
    }
}
