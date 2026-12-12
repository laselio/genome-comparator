import java.util.ArrayList;


/**
 * gets gets a list of k-mers and returns the 10000 smallest HashValues
 * @param kMers
 * @return
 */
public ArrayList<Long> hashValues(ArrayList<Long> kMers) {
    return hashValues(kMers, 1000);
}
/**
 * gets a list of k-mers and returns the s smallest HashValues
 * @param kMers
 * @param s
 * @return
 */
public ArrayList<Long> hashValues(ArrayList<Long> kMers, int s) {

    ArrayList<Long> AllHashValues = new ArrayList<>();
     //Todo füllen mit A 64-bit hash function (MurmurHash3, or a published mixing
    //TODO function) and the set of the s smallest distinct hash values of a genome,

    return AllHashValues;
}

/**
 * saves sketch at path
 * @param sktech
 * @param path
 */
public void saveSketch (ArrayList<Long> sktech, String path){
    //todo save sketch at path
}

/**
 * gets sketch from path
 * @param path
 * @return
 */
public ArrayList<Long> getSketch (String path){
    //todo gets sketch from path
    ArrayList<Long> sketch= new ArrayList<>();
    return sketch;
}






void main() {

}