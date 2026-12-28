package distances;

import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.SortedSet;
import java.util.TreeSet;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;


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
     * @param sketch
     * @param path
     */
    public static void saveSketch(SortedSet<Long> sketch, String path) {

        try (DataOutputStream out = new DataOutputStream(
                new FileOutputStream(path))) {

            out.writeInt(sketch.size());

            for (Long hash : sketch) {
                out.writeLong(hash);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * gets sketch from path
     *
     * @param path
     * @return
     */
    public static SortedSet<Long> getSketch(String path) {

        SortedSet<Long> sketch = new TreeSet<>(Long::compareUnsigned);

        try (DataInputStream in = new DataInputStream(
                new FileInputStream(path))) {

            int size = in.readInt();

            for (int i = 0; i < size; i++) {
                sketch.add(in.readLong());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return sketch;
    }
}