package org.dataalgorithms.chap12.mapreduce;

import java.util.List;
import java.util.ArrayList;

import org.apache.hadoop.io.WritableComparable;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class KMeansVector extends ArrayList<Double> implements WritableComparable<KMeansVector> {
    public KMeansVector() {
        super();
    }
    public KMeansVector(List<Double> values) {
        super(values);
    }

    public static KMeansVector zeroVector(int d) {
        if (d < 0) {
            throw new IllegalArgumentException("d must be non-negative");
        }
        return new KMeansVector(IntStream.range(0, d).mapToObj(it -> Double.valueOf(0.0)).collect(Collectors.toList()));
    }

    public void plusequal(KMeansVector other) {
        if (other == null || this.size() != other.size()) {
            throw new IllegalArgumentException("plusequal must take a non-null KMeansVector of the same dimension");
        }
        for (int i = 0; i < this.size(); i++) {
            this.set(i, this.get(i) + other.get(i));
        }
    }

    public void divideequal(double d) {
        for (int i = 0; i < this.size(); i++) {
            this.set(i, this.get(i)/d);
        }
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeInt(this.size());
        for (int i = 0; i < this.size(); i++) {
            out.writeDouble(this.get(i));
        }
    }

    @Override
    public void readFields(DataInput in) throws IOException {
        this.clear();
        int size = in.readInt();
        for (int i = 0; i < size; i++) {
            this.add(in.readDouble());
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this.size(); i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(this.get(i));
        }
        return sb.toString();
    }

    @Override
    public int compareTo(KMeansVector other) {
        int i = 0;
        for (; i < this.size() && i < other.size(); i++) {
            int c = this.get(i).compareTo(other.get(i));
            if (c != 0) {
                return c;
            }
        }
        if (i < this.size()) {
            return 1;
        }
        if (i < other.size()) {
            return -1;
        }
        return 0;
    }
}
