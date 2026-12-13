package distances;

import io.FastaRecord;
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
    List<FastaRecord> fakeRecords;

    List<FastaRecord> listOfFakeRecords = new ArrayList<>();
    @Mock
    FastaRecord fakeRecord1;
    @Mock
    FastaRecord fakeRecord2;
    @Mock
    FastaRecord fakeRecord3;

    @Mock
    DistanceMeasure fakeDistanceMeasure;

    public void init_fakeDistanceMeasureAndListOfFakeRecords(){
        when(fakeRecord1.getIdentifier()).thenReturn("A");
        listOfFakeRecords.add(fakeRecord1);
        when(fakeRecord2.getIdentifier()).thenReturn("B");
        listOfFakeRecords.add(fakeRecord2);
        when(fakeRecord3.getIdentifier()).thenReturn("C");
        listOfFakeRecords.add(fakeRecord3);

        //Return 0 for the same values, 1 for A and C, 2 for A and C, 3 for B and C
        willReturn(1.0).given(fakeDistanceMeasure).getDistance(fakeRecord1, fakeRecord2);
        willReturn(1.0).given(fakeDistanceMeasure).getDistance(fakeRecord2, fakeRecord1);
        willReturn(2.0).given(fakeDistanceMeasure).getDistance(fakeRecord1, fakeRecord3);
        willReturn(2.0).given(fakeDistanceMeasure).getDistance(fakeRecord3, fakeRecord1);
        willReturn(3.0).given(fakeDistanceMeasure).getDistance(fakeRecord2, fakeRecord3);
        willReturn(3.0).given(fakeDistanceMeasure).getDistance(fakeRecord3, fakeRecord2);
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
        DistanceMatrix matrix = new DistanceMatrix(listOfFakeRecords, fakeDistanceMeasure);
        List<String> expected = listOfFakeRecords.stream().map(FastaRecord::getIdentifier).toList();
        List<String> actual = matrix.getIdentifiers();
        assertTrue(actual.size() == expected.size()
                && actual.containsAll(expected)
                && expected.containsAll(actual));
    }

    @Test
    public void getIdentifiersOrderIsConsistentWithGetIdentifier(){
        init_fakeDistanceMeasureAndListOfFakeRecords();
        DistanceMatrix matrix = new DistanceMatrix(listOfFakeRecords, fakeDistanceMeasure);
        List<String> identifiers = matrix.getIdentifiers();
        for(int i = 0; i < identifiers.size(); i++){
            assertEquals(identifiers.get(i), matrix.getIdentifier(i));
        }
    }

    @Test
    public void distanceValuesAreAtCorrectPlaces(){
        init_fakeDistanceMeasureAndListOfFakeRecords();
        DistanceMatrix matrix = new DistanceMatrix(listOfFakeRecords, fakeDistanceMeasure);
        for(var firstRecord : listOfFakeRecords){
            for(var secondRecord : listOfFakeRecords){
                String firstId = firstRecord.getIdentifier();
                String secondId = secondRecord.getIdentifier();
                if(firstId.equals(secondId)){
                   continue;
                }
                assertEquals(matrix.get(firstId, secondId), fakeDistanceMeasure.getDistance(firstRecord, secondRecord));
            }
        }
    }

    @Test
    public void accessingByIdYieldsSameResultAsAccessingByIndex(){
        init_fakeDistanceMeasureAndListOfFakeRecords();
        DistanceMatrix matrix = new DistanceMatrix(listOfFakeRecords, fakeDistanceMeasure);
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
        DistanceMatrix matrix = new DistanceMatrix(listOfFakeRecords, fakeDistanceMeasure);
        for(int i = 0; i < matrix.size(); i++){
            for(int j = 0; j < matrix.size(); j++){
                if(i==j){
                    continue;
                }
                assertEquals(matrix.get(i, j), matrix.get(j, i));
            }
        }
    }

    //ToDo Tests for String representation and lower triangle representation

}
