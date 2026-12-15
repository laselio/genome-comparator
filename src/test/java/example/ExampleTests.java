package example;

import org.junit.jupiter.api.*;

class ExampleTests {

    @BeforeAll
    static void initAll() {
    }

    @BeforeEach
    void init() {
    }

    @Test
    @Disabled("for demonstration purposes")
    void skippedTest() {
        // not executed
    }

    @Test
    void someTest() {
        var expected = 4;
        var actual = 2+2;
        Assertions.assertEquals(actual, expected);
    }

    @AfterEach
    void tearDown() {
    }

    @AfterAll
    static void tearDownAll() {
    }

}