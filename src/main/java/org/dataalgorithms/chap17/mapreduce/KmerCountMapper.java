package org.dataalgorithms.chap17.mapreduce;

import java.io.IOException;
//
import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.mapreduce.Mapper.Context;

/**
 * Counts the kmers in each sequence.
 *
 * For each sequence, identify all k-mers 
 * and emit them as (<b>kmer</b>, <b>1</b>).
 *
 * @author Mahmoud Parsian
 */

public class KmerCountMapper
   extends Mapper<LongWritable, Text, Text, IntWritable> {
   
   private final static IntWritable ONE = new IntWritable(1);

   protected int k; // k in k-mer 

   private final Text kmerKey = new Text();

   @Override
   protected void setup(Context context)
      throws IOException,InterruptedException {
      Configuration conf = context.getConfiguration();    
      this.k = conf.getInt("k.mer", 3); // default k=3 
   }

   @Override
   public void map(LongWritable key, Text value, Context context)
      throws IOException, InterruptedException {
      String sequence = value.toString();
      if (sequence.startsWith("@") ||
          sequence.startsWith("+") ||
          sequence.startsWith(";") ||
          sequence.startsWith("!") ||
          sequence.startsWith("-") ||
          // (above, rules from the book https://archive.org/details/dataalgorithms0000pars/page/400/mode/2up ,
          //  are not consistent with FASTQ definition generally, as quality line doesn't have to begin with ";"/"!", etc
          //  see e.g. https://pmc.ncbi.nlm.nih.gov/articles/PMC2847217/pdf/gkp1137.pdf or https://en.wikipedia.org/w/index.php?title=FASTQ_format&oldid=1379550499 
          // so add additional filter for substantial non ATCG content )
          sequence.replaceAll("[^ATCG]", "").length() < sequence.length()*0.50
          ) {
          // For preprocessing step described at e.g. https://archive.org/details/dataalgorithms0000pars/page/400/mode/2up of the book
          // (which is not following the full ruleset for parsing FASTQ, see e.g. https://pmc.ncbi.nlm.nih.gov/articles/PMC2847217/pdf/gkp1137.pdf )
          // w/out this step e.g. https://github.com/mahmoudparsian/data-algorithms-book/blob/37d07576ba56c0f94cf69842ae3cb82108178d73/data/SP1.fq
          // as recommended to be used with KmerCountDriver at https://github.com/mahmoudparsian/data-algorithms-book/blob/37d07576ba56c0f94cf69842ae3cb82108178d73/docs/chapters/chap17.md?plain=1#L54
          // will cause the output of kmers including non-biological metadata.

	  // (For a more complete approach, see Chap24's FastqRecordReader where a more robust FASTQ reader is introduced using Job.setInputFormatClass, https://github.com/mahmoudparsian/data-algorithms-book/blob/37d07576ba56c0f94cf69842ae3cb82108178d73/src/main/java/org/dataalgorithms/chap24/mapreduce/FastqRecordReader.java#L87 , though it still assumes each sequence/quality entry is a single line. Chap24 also loosens the expectation of ATCG being upper-cased / capital letters.)
          return;
      }
      for (int i=0; i < sequence.length() -k+1; i++) {
         String kmer = KmerUtil.getKmer(sequence, i, k);
         kmerKey.set(kmer);
         // for now have to use new instances so Mockito can test the outputs
         context.write(new Text(kmerKey.toString()), new IntWritable(ONE.get()));
      }
   }
   
}
