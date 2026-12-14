package utils;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static utils.NameService.*;

public class NameServiceTests {

    @Test
    public void namesContainBothSubNames(){
        String a = "A";
        String b = "B";
        String result = generateLabel(a, b);
        assertTrue(result.contains(a) && result.contains(b));
    }

    @Test
    public void namingIsReversible(){
        List<String> expected = new ArrayList<>();
        expected.add("A");
        expected.add("B");
        String label = generateLabel(expected.getFirst(), expected.getLast());
        List<String> result = decodeLabel(label);
        assertTrue(expected.containsAll(result) && result.containsAll(expected));
    }

    @Test
    public void namingIsReversibleMultipleLevels(){
        List<String> expected = new ArrayList<>();
        expected.add("A");
        expected.add("B");
        expected.add("C");
        expected.add("D");
        String label = generateLabel(expected.getFirst(), expected.get(1));
        label = generateLabel(label, expected.get(2));
        label = generateLabel(label, expected.get(3));
        List<String> result = decodeLabel(label);
        assertTrue(expected.containsAll(result) && result.containsAll(expected));
    }

    @Test
    public void namingIsReversibleMultipleLevelsDifferentOrder(){
        List<String> expected = new ArrayList<>();
        expected.add("A");
        expected.add("B");
        expected.add("C");
        expected.add("D");
        String label1 = generateLabel(expected.getFirst(), expected.get(1));
        String label2 = generateLabel(expected.get(2), expected.get(3));
        String label = generateLabel(label1, label2);
        List<String> result = decodeLabel(label);
        assertTrue(expected.containsAll(result) && result.containsAll(expected));
    }

    @Test
    public void makeSampleLabelValidDoesNotChangeAlphanumericLabelsAndDots(){
        String expected = "ABUIFGVHWUI.1273478";
        String actual = makeSampleLabelValid(expected);
        assertEquals(expected, actual);
    }

    @Test
    //This basically tests if the method does anything. In order to decode the labels, it has to insert some spacers
    //So those should be removed.
    public void makeSampleLabelValidDoesChangeGeneratedLabels(){
        String a = "A";
        String b = "B";
        String label = generateLabel(a, b);
        String actual = makeSampleLabelValid(label);
        assertNotEquals(label, actual);
    }

    @Test
    public void decodeTopLayerWorksOnFirstDegreeName(){
        List<String> expected = new ArrayList<>();
        expected.add("A");
        expected.add("B");
        String label = generateLabel(expected.getFirst(), expected.getLast());
        List<String> result = decodeTopLevelOfLabel(label);
        assertTrue(expected.containsAll(result) && result.containsAll(expected));
    }

    @Test
    public void decodeTopLayerWorksOnSecondDegreeName(){
        List<String> expected = new ArrayList<>();
        expected.add(generateLabel("A", "B"));
        expected.add("C");
        String label = generateLabel(expected.getFirst(), expected.getLast());
        List<String> result = decodeTopLevelOfLabel(label);
        assertTrue(expected.containsAll(result) && result.containsAll(expected));
    }
}
