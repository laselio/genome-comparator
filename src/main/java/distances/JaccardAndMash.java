package distances;

import java.util.SortedSet;

public class JaccardAndMash{
    /**
     * the numerator of the estimate of the Jaccard index (Section 14.1.3): the number of values
     * of the merged sketch S(A u B), the s smallest values of the two sketches together, that
     * occur in both sketches
     *
     * @param s       the sketch size
     * @param sketchA the sketch of the first genome
     * @param sketchB the sketch of the second genome
     * @return the number of shared values of the merged sketch
     */
    public static int countShared(int s, SortedSet<Long> sketchA, SortedSet<Long> sketchB) {
        // todo implement, change despription,
        //todo change everything to sorted set?
        return 0;
    }

    /**
     * the Mash distance for an estimate of the Jaccard index (Section 14.1.5); 1 if the estimate is 0
     *
     * @param k       the word length
     * @param jaccard the estimate of the Jaccard index
     * @return the Mash distance
     */
    public static double computeMashDistance(int k, double jaccard) {
        // todo  implement
        return 0.0;
    }
}