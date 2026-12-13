package distances;

import io.FastaRecord;

public interface DistanceMeasure {
    double getDistance(FastaRecord a, FastaRecord b);
}
