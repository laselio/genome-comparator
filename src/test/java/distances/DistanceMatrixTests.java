package distances;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DistanceMatrixTests {

    @Mock
    DistanceMeasure distanceMeasureAlwaysOne;

    @Mock
    List<String> fakeRecords;

    static List<String> fakeSamples = new ArrayList<>();

    @Mock
    DistanceMeasure fakeDistanceMeasure;

    @BeforeAll
    static void init(){
        fakeSamples.add("A");
        fakeSamples.add("B");
        fakeSamples.add("C");
    }

    public void init_fakeDistanceMeasureAndListOfFakeRecords(){
        //Return 0 for the same values, 1 for A and C, 2 for A and C, 3 for B and C
        willReturn(1.0).given(fakeDistanceMeasure).getDistance("A", "B");
        willReturn(1.0).given(fakeDistanceMeasure).getDistance("B", "A");
        willReturn(2.0).given(fakeDistanceMeasure).getDistance("A", "C");
        willReturn(2.0).given(fakeDistanceMeasure).getDistance("C", "A");
        willReturn(3.0).given(fakeDistanceMeasure).getDistance("B", "C");
        willReturn(3.0).given(fakeDistanceMeasure).getDistance("C", "B");
    }




    @ParameterizedTest
    @ValueSource(ints = {2, 3, 5, 10, 100})
    public void matrixSize(int expected_size){
        when(fakeRecords.size()).thenReturn(expected_size);
        DistanceMatrix matrix = new DistanceMatrix(fakeRecords, distanceMeasureAlwaysOne);
        int actual_size = matrix.size();
        assertEquals(expected_size, actual_size);
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 3, 5, 10, 100})
    public void nonDiagonalIsFilled(int size){
        when(fakeRecords.size()).thenReturn(size);
        when(distanceMeasureAlwaysOne.getDistance(any(), any())).thenReturn(1.0);
        DistanceMatrix matrix = new DistanceMatrix(fakeRecords, distanceMeasureAlwaysOne);
        for(int i = 0; i < size; i++){
            for(int j = 0; j < size ; j++){
                if(i != j){
                    assertEquals(1.0, matrix.get(i,j));
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 3, 5, 10, 100})
    public void diagonalIsZero(int size){
        when(fakeRecords.size()).thenReturn(size);
        when(distanceMeasureAlwaysOne.getDistance(any(), any())).thenReturn(1.0);
        DistanceMatrix matrix = new DistanceMatrix(fakeRecords, distanceMeasureAlwaysOne);
        for(int i = 0; i < size; i++){
            assertEquals(0, matrix.get(i,i));
        }
    }

    @Test
    public void getIdentifiersReturnsOriginalIdentifiers(){
        init_fakeDistanceMeasureAndListOfFakeRecords();
        DistanceMatrix matrix = new DistanceMatrix(fakeSamples, fakeDistanceMeasure);
        List<String> expected = fakeSamples;
        List<String> actual = matrix.getIdentifiers();
        assertTrue(actual.size() == expected.size()
                && actual.containsAll(expected)
                && expected.containsAll(actual));
    }

    @Test
    public void getIdentifiersOrderIsConsistentWithGetIdentifier(){
        init_fakeDistanceMeasureAndListOfFakeRecords();
        DistanceMatrix matrix = new DistanceMatrix(fakeSamples, fakeDistanceMeasure);
        List<String> identifiers = matrix.getIdentifiers();
        for(int i = 0; i < identifiers.size(); i++){
            assertEquals(identifiers.get(i), matrix.getIdentifier(i));
        }
    }

    @Test
    public void distanceValuesAreAtCorrectPlaces(){
        init_fakeDistanceMeasureAndListOfFakeRecords();
        DistanceMatrix matrix = new DistanceMatrix(fakeSamples, fakeDistanceMeasure);
        for(var firstId : fakeSamples){
            for(var secondId : fakeSamples){
                if(firstId.equals(secondId)){
                   continue;
                }
                assertEquals(matrix.get(firstId, secondId), fakeDistanceMeasure.getDistance(firstId, secondId));
            }
        }
    }

    @Test
    public void accessingByIdYieldsSameResultAsAccessingByIndex(){
        init_fakeDistanceMeasureAndListOfFakeRecords();
        DistanceMatrix matrix = new DistanceMatrix(fakeSamples, fakeDistanceMeasure);
        for(int i = 0; i<matrix.size(); i++){
            String firstId = matrix.getIdentifier(i);
            for(int j = 0; j < matrix.size() ; j++){
                String secondId = matrix.getIdentifier(j);
                if(firstId.equals(secondId)){
                    continue;
                }
                assertEquals(matrix.get(firstId, secondId), matrix.get(i, j));
            }
        }
    }

    @Test
    public void matrixIsSymmetrical(){
        init_fakeDistanceMeasureAndListOfFakeRecords();
        DistanceMatrix matrix = new DistanceMatrix(fakeSamples, fakeDistanceMeasure);
        for(int i = 0; i < matrix.size(); i++){
            for(int j = 0; j < matrix.size(); j++){
                if(i==j){
                    continue;
                }
                assertEquals(matrix.get(i, j), matrix.get(j, i));
            }
        }
    }

    @Test
    public void findMin(){
        init_fakeDistanceMeasureAndListOfFakeRecords();
        DistanceMatrix matrix = new DistanceMatrix(fakeSamples, fakeDistanceMeasure);
        String expectedId1 = "A";
        String expectedId2 = "B";
        double expectedValue = 1.0;
        MatrixEntry actual = matrix.getMinimum();
        assertTrue(actual.id1().equals(expectedId1) || actual.id2().equals(expectedId1));
        assertTrue(actual.id1().equals(expectedId2) || actual.id2().equals(expectedId2));
        assertTrue(Math.abs(actual.value() - expectedValue) < 0.0001);
    }

    //ToDo Tests for String representation and lower triangle representation

}
