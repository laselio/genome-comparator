package trees;

import distances.DistanceMatrix;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static utils.NameService.decodeTopLevelOfLabel;

@ExtendWith(MockitoExtension.class)
public class PhyloTreeTests {

    @Mock
    DistanceMatrix fakeDistances;

    @Test
    public void unmergedTreeHasRightStructure(){
        List<String> fakeIds = new ArrayList<>();
        fakeIds.add("A");
        fakeIds.add("B");
        fakeIds.add("C");
        fakeIds.add("D");

        when(fakeDistances.getIdentifiers()).thenReturn(fakeIds);
        PhyloTree tree = new PhyloTree(fakeDistances);
        String actual = tree.toString();
        //because order is not guaranteed, we first check if it has brackets and the semicolon at the ends
        //then we split the remaining part by ',' and check if it contains the correct fragments
        assertEquals('(', actual.charAt(0));
        assertEquals(')', actual.charAt(actual.length()-2));
        assertEquals(';', actual.charAt(actual.length()-1));
        List<String> fragments = List.of(actual.substring(1, actual.length() - 2).split(","));
        List<String> expectedFragments = new ArrayList<>();
        expectedFragments.add("A:Infinity");
        expectedFragments.add("B:Infinity");
        expectedFragments.add("C:Infinity");
        expectedFragments.add("D:Infinity");
        assertTrue(fragments.containsAll(expectedFragments) && expectedFragments.containsAll(fragments));
    }

    @Test
    public void TreeWithOneMerge(){
        List<String> fakeIds = new ArrayList<>();
        fakeIds.add("A");
        fakeIds.add("B");
        fakeIds.add("C");
        fakeIds.add("D");

        when(fakeDistances.getIdentifiers()).thenReturn(fakeIds);
        PhyloTree tree = new PhyloTree(fakeDistances);
        tree.merge("A", "B", 1.0, 1.0);
        String actual = tree.toString();
        //because order is not guaranteed, we first check if it has brackets and the semicolon at the ends
        assertEquals('(', actual.charAt(0));
        assertEquals(')', actual.charAt(actual.length()-2));
        assertEquals(';', actual.charAt(actual.length()-1));
        //In this case we just check whether the correct subtrees are contained, that is one subtree
        // (surrounded by brackets) containing A,B and the remaining subtrees must also still exist
        List<List<String>> subtrees = Stream.of(
                actual.substring(1, actual.length() - 2)
                        .split("[()]")
                )
                .filter(s -> !s.isEmpty())
                .map(s -> List.of(s.split(",")))
                .toList();
        assertTrue(2 == subtrees.size() || 3 == subtrees.size()); //one subtree should be the one containing
        // A,B, the remaining unmerged nodes are either in the same subtree (if the A,B one was to the side) or in
        // different subtrees if the (A,B) subtree was in between.
        List<String> subtreeABFragments = new ArrayList<>();
        subtreeABFragments.add("A:1.00000");
        subtreeABFragments.add("B:1.00000");
        //either the first or second subtree contains exactly the A and B fragments
        boolean ABAreASubtree = false;
        for(var subtree : subtrees){
            if (subtree.containsAll(subtreeABFragments)
                    && subtreeABFragments.containsAll(subtree)) {
                ABAreASubtree = true;
                break;
            }
        }
        assertTrue(ABAreASubtree);
        //C and D are still contained in some subtree
        boolean Ccontained = false;
        boolean Dcontained = false;
        for(var subtree : subtrees){
            if(subtree.contains("C:Infinity")){
                Ccontained = true;
            }
            if(subtree.contains("D:Infinity")){
                Dcontained = true;
            }
        }
        assertTrue(Ccontained && Dcontained);
    }

    @Test
    public void mergeReturnsProperName(){
        List<String> fakeIds = new ArrayList<>();
        fakeIds.add("A");
        fakeIds.add("B");
        fakeIds.add("C");
        fakeIds.add("D");

        when(fakeDistances.getIdentifiers()).thenReturn(fakeIds);
        PhyloTree tree = new PhyloTree(fakeDistances);
        String result = tree.merge("A", "B", 1.0, 1.0);
        List<String> decomposedResult = decodeTopLevelOfLabel(result);
        List<String> expected = new ArrayList<>();
        expected.add("A");
        expected.add("B");
        assertTrue(expected.containsAll(decomposedResult) && decomposedResult.containsAll(expected));
    }

    //because of how difficult it is to check the Newick strings I won't do any tests with deeper trees for now
}
