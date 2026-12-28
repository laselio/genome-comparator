
package distances;

import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.SortedSet;
import java.util.TreeSet;

class HashingTests {

    private Path tempFile;

    @BeforeAll
    static void initAll() {
    }

    @BeforeEach
    void init() throws Exception {
        tempFile = Files.createTempFile("sketch-test", ".bin");
    }

    @Test
    void testGetByteArray() {

        ArrayList<Long> data = new ArrayList<>();
        data.add(1L);
        data.add(256L);
        data.add(123456L);

        ArrayList<byte[]> actual = Hashing.getByteArray(data);

        Assertions.assertEquals(3, actual.size());

        Assertions.assertArrayEquals(
                ByteBuffer.allocate(Long.BYTES)
                        .order(ByteOrder.LITTLE_ENDIAN)
                        .putLong(1L)
                        .array(),
                actual.get(0)
        );

        Assertions.assertArrayEquals(
                ByteBuffer.allocate(Long.BYTES)
                        .order(ByteOrder.LITTLE_ENDIAN)
                        .putLong(256L)
                        .array(),
                actual.get(1)
        );

        Assertions.assertArrayEquals(
                ByteBuffer.allocate(Long.BYTES)
                        .order(ByteOrder.LITTLE_ENDIAN)
                        .putLong(123456L)
                        .array(),
                actual.get(2)
        );
    }

    @Test
    void testGetByteArrayEmpty() {

        ArrayList<Long> data = new ArrayList<>();

        ArrayList<byte[]> actual = Hashing.getByteArray(data);

        Assertions.assertTrue(actual.isEmpty());
    }

    @Test
    void testHashValues() {

        ArrayList<Long> kMers = new ArrayList<>();

        for (long i = 0; i < 10; i++) {
            kMers.add(i);
        }

        SortedSet<Long> actual = Hashing.hashValues(kMers, 5);

        Assertions.assertEquals(5, actual.size());
    }

    @Test
    void testHashValuesDefault() {

        ArrayList<Long> kMers = new ArrayList<>();

        for (long i = 0; i < 10; i++) {
            kMers.add(i);
        }

        SortedSet<Long> actual = Hashing.hashValues(kMers);

        Assertions.assertEquals(10, actual.size());
    }

    @Test
    void testHashValuesEmpty() {

        ArrayList<Long> kMers = new ArrayList<>();

        SortedSet<Long> actual = Hashing.hashValues(kMers, 5);

        Assertions.assertTrue(actual.isEmpty());
    }

    @Test
    void testHashValuesInvalidS() {

        ArrayList<Long> kMers = new ArrayList<>();
        kMers.add(1L);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> Hashing.hashValues(kMers, 0)
        );

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> Hashing.hashValues(kMers, -1)
        );
    }

    @Test
    void testHashValuesDistinct() {

        ArrayList<Long> kMers = new ArrayList<>();

        kMers.add(1L);
        kMers.add(1L);
        kMers.add(2L);
        kMers.add(2L);

        SortedSet<Long> actual = Hashing.hashValues(kMers, 10);

        Assertions.assertEquals(2, actual.size());
    }

    @Test
    void testSaveAndGetSketch()  throws Exception {

        SortedSet<Long> expected =
                new TreeSet<>(Long::compareUnsigned);

        expected.add(1L);
        expected.add(256L);
        expected.add(123456L);

        Hashing.saveSketch(expected, tempFile.toString());

        SortedSet<Long> actual =
                Hashing.getSketch(tempFile.toString());

        Assertions.assertEquals(expected, actual);
    }

    @Test
    void testSaveAndGetEmptySketch()  throws Exception {

        SortedSet<Long> expected =
                new TreeSet<>(Long::compareUnsigned);

        Hashing.saveSketch(expected, tempFile.toString());

        SortedSet<Long> actual =
                Hashing.getSketch(tempFile.toString());

        Assertions.assertTrue(actual.isEmpty());
    }

    @Test
    void testGetSketchUnsignedOrder() throws IOException {
        SortedSet<Long> sketch = new TreeSet<>(Long::compareUnsigned);

        sketch.add(1L);
        sketch.add(Long.MIN_VALUE);
        sketch.add(-1L);

        Hashing.saveSketch(sketch, tempFile.toString());

        SortedSet<Long> actual = Hashing.getSketch(tempFile.toString());

        Assertions.assertEquals(1L, actual.first());
        Assertions.assertEquals(-1L, actual.last());
        Assertions.assertTrue(actual.contains(Long.MIN_VALUE));
    }

    @Test
    void testGetSketchInvalidPath() {

        Assertions.assertThrows(
                IOException.class,
                () -> Hashing.getSketch("nonexistent-file.bin")
        );
    }

    @AfterEach
    void tearDown() throws Exception {
        Files.deleteIfExists(tempFile);
    }

    @AfterAll
    static void tearDownAll() {
    }
}
