package distances;

import java.util.SortedSet;
import java.util.TreeSet;

public class JaccardAndMash{
    /**
     * the numerator of the estimate of the Jaccard index (Section 14.1.3): the number of values
     * of the merged sketch S(A u B), the s smallest values of the two sketches together, that
     * occur in both sketches
     * This is the same solution as used in assignment 07 from Janssen and Thon.
     *
     * @param s       the sketch size
     * @param sketchA the sketch of the first genome
     * @param sketchB the sketch of the second genome
     * @return the number of shared values of the merged sketch
     */
    public static int countShared(int s, SortedSet<Long> sketchA, SortedSet<Long> sketchB) {
        TreeSet<Long> shared = new TreeSet<>();
        shared.addAll(sketchA);
        shared.addAll(sketchB);
        while(shared.size() > s){
            shared.remove(shared.last());
        }
        shared.retainAll(sketchA);
        shared.retainAll(sketchB);
        return shared.size();
    }

    /**
     * the Mash distance for an estimate of the Jaccard index (Section 14.1.5); 1 if the estimate is 0
     *This is tha same solution as in assignment 07 from Janssen and Thon
     * @param k       the word length
     * @param jaccard the estimate of the Jaccard index
     * @return the Mash distance
     */
    public static double computeMashDistance(int k, double jaccard) {
        return - (1 / (double) k) * Math.log((2*jaccard)/(1+jaccard));
    }
}