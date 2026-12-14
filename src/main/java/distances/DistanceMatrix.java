package distances;

import java.util.ArrayList;
import java.util.List;

public class DistanceMatrix{

    public DistanceMatrix(List<String> samples, DistanceMeasure distanceMeasure){
        this.identifiers = samples;
        this.matrix = new double[samples.size()][samples.size()];
        for (int i = 0; i < matrix.length; i++){
            for (int j = 0; j < matrix.length; j++){
                if(i != j){
                    matrix[i][j] = distanceMeasure.getDistance(samples.get(i), samples.get(j));
                }
            }
        }
    }

    private final List<String> identifiers;
    private final double[][] matrix;

    public int size(){
        //distance matrices are always square, so this value covers both dimensions
        return matrix.length;
    }

    public double get(String identifier1, String identifier2){
        int index1 = this.identifiers.indexOf(identifier1);
        int index2 = this.identifiers.indexOf(identifier2);
        return this.get(index1, index2);
    }

    public double get(int index1, int index2){
        return matrix[index1][index2];
    }

    public String getIdentifier(int index){
        return this.identifiers.get(index);
    }

    //guarantees the same ordering as in the matrix
    public List<String> getIdentifiers(){
        return new ArrayList<>(identifiers);
    }

    // This will return the Matrix in Phylip format
    public String toString(){
        return "";
    }

    public String lowerTriangle(){
        return "";
    }

}