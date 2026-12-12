
/**
 *creates the canonical smaller k-mer lexicographical from string and revesed compliment as long
 * @param SeqPiece
 * @return
 */
public long findCanonicalK_mers(String SeqPiece) {
    StringBuilder compliment = new StringBuilder();

    for (int i = 0, n = SeqPiece.length(); i < n; i++) {
        if (SeqPiece.charAt(i) == 'A') {
            compliment.append("T");
        }
        else if (SeqPiece.charAt(i) == 'T') {
            compliment.append("A");
        }
        else if (SeqPiece.charAt(i) == 'C') {
            compliment.append("G");
        }
        else if (SeqPiece.charAt(i) == 'G') {
            compliment.append("C");
        }
        else {
            throw new IllegalArgumentException("Invalid DNA base");
        }
    }
    String reversedCompliment = compliment.reverse().toString();






    long seqLong = encodeKmer(SeqPiece);
    long revComplLong = encodeKmer(reversedCompliment);

    return Long.compareUnsigned(seqLong, revComplLong) <= 0
            ? seqLong
            : revComplLong;
}

public long changeEncodeKmer (long oldEncodedKMer, char newBase, int k) {

    int base ;
    if (newBase == 'A' ){
        base = 0;}
    else if (newBase == 'C') {
        base = 1;
    } else if (newBase == 'G') {
        base = 2;
    } else if (newBase == 'T') {
        base = 3;
    } else {
        throw new IllegalArgumentException("Invalid DNA base");

    }

    long mask = (k == 32)
            ? -1L
            : (1L << (2 * k)) - 1;
    long encodedKmer = (oldEncodedKMer << 2) & mask;

    encodedKmer = encodedKmer | base;


    return encodedKmer;
}

/**
 * creates long from String
 * @param sequence
 * @return
 */
public long encodeKmer(String sequence) {

    long encodedKmer = 0;

    for (int i = 0; i < sequence.length(); i++) {

        int base;

        switch (sequence.charAt(i)) {
            case 'A': base = 0; break;
            case 'C': base = 1; break;
            case 'G': base = 2; break;
            case 'T': base = 3; break;
            default:
                throw new IllegalArgumentException("Invalid DNA base");
        }

        encodedKmer = (encodedKmer << 2) | base;
    }

    return encodedKmer;
}



void main() {
    long rrr = findCanonicalK_mers("AATAGC");
    System.out.println(rrr);
    long fff = changeEncodeKmer(rrr, 'T', 6);
    System.out.println(fff);

}
