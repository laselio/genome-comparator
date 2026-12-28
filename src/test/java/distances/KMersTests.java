
package distances;

import org.junit.jupiter.api.*;

import java.util.ArrayList;

class KMersTests {

    @BeforeAll
    static void initAll() {
    }

    @BeforeEach
    void init() {
    }

    @Test
    void testReversedCompliment() {
        String expected = "GCTT";
        String actual = KMers.reversedCompliment("AAGC");

        Assertions.assertEquals(expected, actual);
    }

    @Test
    void testReversedComplimentPalindrome() {
        String expected = "ACGT";
        String actual = KMers.reversedCompliment("ACGT");

        Assertions.assertEquals(expected, actual);
    }

    @Test
    void testReversedComplimentInvalidBase() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> KMers.reversedCompliment("AACX")
        );
    }

    @Test
    void testEncodeKmer() {
        long expected = 27L;
        long actual = KMers.encodeKmer("ACGT");

        Assertions.assertEquals(expected, actual);
    }

    @Test
    void testEncodeKmerSingleBase() {
        long expected = 3L;
        long actual = KMers.encodeKmer("T");

        Assertions.assertEquals(expected, actual);
    }

    @Test
    void testEncodeKmerInvalidBase() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> KMers.encodeKmer("ACGX")
        );
    }

    @Test
    void testChangeEncodeKmer() {
        long oldEncodedKmer = KMers.encodeKmer("ACG");

        long expected = KMers.encodeKmer("CGT");
        long actual = KMers.changeEncodeKmer(
                oldEncodedKmer, 'T', 3
        );

        Assertions.assertEquals(expected, actual);
    }

    @Test
    void testChangeEncodeKmerInvalidBase() {
        long oldEncodedKmer = KMers.encodeKmer("ACG");

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> KMers.changeEncodeKmer(
                        oldEncodedKmer, 'X', 3
                )
        );
    }

    @Test
    void testFindCanonicalKMers() {
        ArrayList<Long> expected = new ArrayList<>();
        expected.add(0L);
        expected.add(1L);
        expected.add(6L);

        ArrayList<Long> actual =
                KMers.findCanonicalK_mers("AACG", 2);

        Assertions.assertEquals(expected, actual);
    }

    @Test
    void testFindCanonical21Mers() {
        ArrayList<Long> expected = new ArrayList<>();
        expected.add(25028704111L);
        expected.add(421234182908L);
        expected.add(1684936731632L);


        ArrayList<Long> actual =
                KMers.findCanonicalK_mers("AACGAGACATGAATGAGGTTTAA");

        Assertions.assertEquals(expected, actual);
    }

    @AfterEach
    void tearDown() {
    }

    @AfterAll
    static void tearDownAll() {
    }
}
