package distances;

import java.util.ArrayList;
import java.util.SortedSet;
import java.util.TreeSet;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import distances.MurmurHash3;


public class Hashing {

    public static ArrayList<byte[]> getByteArray(ArrayList<Long> data) {

        ArrayList<byte[]> byteData = new ArrayList<>();

        for (long value : data) {

            ByteBuffer buffer = ByteBuffer
                    .allocate(Long.BYTES)
                    .order(ByteOrder.LITTLE_ENDIAN);

            buffer.putLong(value);

            byteData.add(buffer.array());
        }

        return byteData;
    }
    /**
     * gets a list of k-mers and returns the 10000 smallest HashValues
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

        if (s <= 0) {
            throw new IllegalArgumentException("s must be greater than 0");
        }

        SortedSet<Long> allHashValues = new TreeSet<>(Long::compareUnsigned);

        ArrayList<byte[]> byteData = getByteArray(kMers);

        for (byte[] kmer : byteData) {

            long hash = MurmurHash3.hash64(kmer, 0);

            allHashValues.add(hash);

            // Keep only the s smallest distinct hash values
            if (allHashValues.size() > s) {
                allHashValues.remove(allHashValues.last());
            }
        }

        return allHashValues;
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