package distances;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.*;
import static utils.NameService.generateLabel;

@ExtendWith(MockitoExtension.class)
public class UPGMADistancesTests {

    DistanceMatrix fakePairwiseDistances = mock(
            DistanceMatrix.class,
            withSettings().strictness(Strictness.LENIENT));

    @Test
    public void queryingPairwiseDistances(){
        double expected = 3.0;
        lenient().when(fakePairwiseDistances.get("A", "B")).thenReturn(expected);
        lenient().when(fakePairwiseDistances.get("B", "A")).thenReturn(expected);
        UPGMADistances dist = new UPGMADistances(fakePairwiseDistances);
        assertEquals(expected, dist.getDistance("A", "B"));
    }

    @Test
    public void queryingFirstOrderLabelDistances() {
        willReturn(3.0).given(fakePairwiseDistances).get("A", "B");
        willReturn(3.0).given(fakePairwiseDistances).get("B", "A");
        willReturn(1.0).given(fakePairwiseDistances).get("C", "A");
        willReturn(1.0).given(fakePairwiseDistances).get("A", "C");
        double expected = 2.0;
        UPGMADistances dist = new UPGMADistances(fakePairwiseDistances);
        assertEquals(expected, dist.getDistance("A", generateLabel("B", "C")));
    }

    @Test
    public void queryingDistanceWithBothGroupsNonTrivial() {
        willReturn(1.0).given(fakePairwiseDistances).get("A", "C");
        willReturn(1.0).given(fakePairwiseDistances).get("C", "A");
        willReturn(2.0).given(fakePairwiseDistances).get("A", "D");
        willReturn(2.0).given(fakePairwiseDistances).get("D", "A");
        willReturn(3.0).given(fakePairwiseDistances).get("B", "C");
        willReturn(3.0).given(fakePairwiseDistances).get("C", "B");
        willReturn(4.0).given(fakePairwiseDistances).get("B", "D");
        willReturn(4.0).given(fakePairwiseDistances).get("D", "B");
        UPGMADistances dist = new UPGMADistances(fakePairwiseDistances);
        double expected = 2.5;
        double actual = dist.getDistance(generateLabel("A", "B"), generateLabel("C", "D"));
        assertEquals(expected, actual);
    }

    @Test
    public void queryingDistanceHigherOrder() {

        willReturn(3.0).given(fakePairwiseDistances).get("A", "B");
        willReturn(3.0).given(fakePairwiseDistances).get("B", "A");
        willReturn(1.0).given(fakePairwiseDistances).get("A", "C");
        willReturn(1.0).given(fakePairwiseDistances).get("C", "A");
        willReturn(2.0).given(fakePairwiseDistances).get("A", "D");
        willReturn(2.0).given(fakePairwiseDistances).get("D", "A");
        UPGMADistances dist = new UPGMADistances(fakePairwiseDistances);
        double expected = 2.0;
        double actual = dist.getDistance("A", generateLabel("B", "C"));
        assertEquals(expected, actual);
    }

}
