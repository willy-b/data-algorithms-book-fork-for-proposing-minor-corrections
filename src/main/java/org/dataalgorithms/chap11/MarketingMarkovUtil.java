package org.dataalgorithms.chap11;

public class MarketingMarkovUtil {
    public static String getElapsedTimeCode(long daysDiff) {
        if (daysDiff < 30) {
            return "S"; // small
        } else if (daysDiff < 60) {
            return "M"; // medium
        } else {
            return "L"; // large
        }
    }

    // Erratum: The book shows these code conditions but inconsistently describes them as if priorAmount and amount were reversed
    // E.g. "L" is described as indicating the current amount is less than the prior amount ("Amount spent compared to previous transaction" "L: Significantly less than"); see https://archive.org/details/dataalgorithms0000pars/page/268/mode/2up p268 Table 11-4 and compare to this code at p270, Example 11-3; Keeping the code as it is in most of the examples and p270 but noting the inconsistency.
    // As long as the meanings of the states are understood by the model users, both versions are acceptable.
    // I am sticking with the form implemented by the author originally (and p270), where "L" means the prior transaction was significantly less than the current one e.g.:
    // - https://github.com/mahmoudparsian/data-algorithms-book/blob/8c62e3de76ea90a5dc8c9a1c85b3ddf854bcdef4/src/main/java/org/dataalgorithms/chap11/spark/SparkMarkov.java#L95
    // - https://github.com/mahmoudparsian/data-algorithms-book/blob/8c62e3de76ea90a5dc8c9a1c85b3ddf854bcdef4/src/main/java/org/dataalgorithms/chap11/spark/SparkMarkovWithLambda.java#L92
    // (originally these were only in the Spark solution, the translation of the transaction list to markov states step was omitted originally from the MapReduce solution; it is now added, requiring refactoring of these mappings to a shared class)
    public static String getAmountRangeCode(int priorAmount, int amount) {
        if (priorAmount < 0.9 * amount) {
            return "L"; // prior amount was significantly less than this amount
        } else if (priorAmount < 1.1 * amount) {
            return "E"; // more or less same
        } else {
            return "G"; // prior amount was significantly greater than this amount
        }
    }
}
