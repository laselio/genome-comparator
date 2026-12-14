package distances;

import java.util.List;

import static utils.NameService.decodeLabel;

public class UPGMADistances implements DistanceMeasure {
    private final DistanceMatrix pairwiseDistances;

    public UPGMADistances(DistanceMatrix pairwiseDistances){
        this.pairwiseDistances = pairwiseDistances;
    }

    @Override
    public double getDistance(String a, String b) {
        List<String> aLabels = decodeLabel(a);
        List<String> bLabels = decodeLabel(b);
        if(aLabels.isEmpty() || bLabels.isEmpty()){
            throw new IllegalArgumentException("labels are invalid");
        }
        double sum = 0.0;
        for(var label : aLabels){
            for( var label2 : bLabels){
                sum += pairwiseDistances.get(label, label2);
            }
        }
        return sum / (aLabels.size() * bLabels.size());
    }
}
