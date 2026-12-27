package distances;

import java.util.ArrayList;
import java.util.SortedSet;
import java.util.TreeSet;


public class Hashing {
    /**
     * gets gets a list of k-mers and returns the 10000 smallest HashValues
     *
     * @param kMers
     * @return
     */
    public static SortedSet<Long> hashValues(ArrayList<Long> kMers) {

        return hashValues(kMers, 1000);
    }

    /**
     * gets a list of k-mers and returns the s smallest HashValues
     *
     * @param kMers
     * @param s
     * @return
     */
    public static SortedSet<Long> hashValues(ArrayList<Long> kMers, int s) {

        SortedSet<Long> AllHashValues = new TreeSet<>();
        //Todo füllen mit A 64-bit hash function (MurmurHash3, or a published mixing
        //TODO function) and the set of the s smallest distinct hash values of a genome,

        return AllHashValues;
    }

    /**
     * saves sketch at path
     *
     * @param sktech
     * @param path
     */
    public static void saveSketch(SortedSet<Long> sktech, String path) {
        //todo save sketch at path
    }

    /**
     * gets sketch from path
     *
     * @param path
     * @return
     */
    public static SortedSet<Long> getSketch(String path) {
        //todo gets sketch from path
        SortedSet<Long> sketch = new TreeSet<>();
        return sketch;
    }
}