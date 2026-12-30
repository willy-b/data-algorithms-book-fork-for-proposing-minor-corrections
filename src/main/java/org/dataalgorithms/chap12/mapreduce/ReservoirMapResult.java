package org.dataalgorithms.chap12.mapreduce;

import org.apache.hadoop.io.Text;
import java.util.List;
import java.util.ArrayList;
import org.apache.hadoop.io.Writable;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class ReservoirMapResult implements Writable, Comparable<ReservoirMapResult> {
    Integer sourceDataSize;
    List<Text> sample;

    public ReservoirMapResult() {}

    public ReservoirMapResult(Integer sourceDataSize, List<Text> sample) {
        this.sourceDataSize = sourceDataSize;
        this.sample = sample;
    }

    public Integer getSourceDataSize() {
        return this.sourceDataSize;
    }

    public List<Text> getSample() {
        return this.sample;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeInt(this.sourceDataSize);
        out.writeInt(this.sample.size());
        for (int i = 0; i < this.sample.size(); i++) {
            Text.writeString(out, this.sample.get(i).toString());
        }
    }

    @Override
    public void readFields(DataInput in) throws IOException {
        this.sourceDataSize = in.readInt();
        int sampleSize = in.readInt();
        this.sample = new ArrayList<>();
        for (int i = 0; i < sampleSize; i++) {
            this.sample.add(new Text(Text.readString(in)));
        }
    }

    @Override
    public int compareTo(ReservoirMapResult other) {
        // descending order of source data size
        int c = -1*this.sourceDataSize.compareTo(other.sourceDataSize);
        if (c != 0) {
            return c;
        }
        int i;
        for (i = 0; i < this.sample.size() && i < other.sample.size(); i++) {
            c = this.sample.get(i).compareTo(other.sample.get(i));
            if (c != 0) { return c; }
        }
        if (i < this.sample.size()) {
            return 1;
        }
        if (i < other.sample.size()) {
            return -1;
        }
        return 0;
    }

    @Override
    public boolean equals(Object o) {
	if (o == null || !(o instanceof ReservoirMapResult)) {
	    return false;
	}
	return this.compareTo((ReservoirMapResult)o) == 0;
    }
}
