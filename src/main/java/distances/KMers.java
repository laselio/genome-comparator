package distances;

import java.util.ArrayList;


public class KMers {

    /**
     * k = 21: splits string in k long pieces, gets canonical k-mer for every piece. returns list of k-mers.
     * @param Sequence
     * @return
     */
    public static  ArrayList<Long> findCanonicalK_mers(String Sequence){
        return findCanonicalK_mers(Sequence, 21);
    }


    /**
     *splits string in k long pieces, gets canonical k-mer for every piece. returns list of k-mers.
     * @param Sequence
     * @param k
     * @return
     */

    public static ArrayList<Long> findCanonicalK_mers(String Sequence, Integer k) {



        ArrayList<Long> kMers = new ArrayList<>();
        long seqLong = 0;
        long revComplLong =0;

        for (Integer kmer = 0; kmer <= Sequence.length()-k; kmer++){
            String reversedCompliment   = reversedCompliment(Sequence.substring(kmer, kmer+k));

            if (kmer == 0){
                seqLong = encodeKmer(Sequence.substring(kmer, kmer+k));
                revComplLong = encodeKmer(reversedCompliment);
            }else{
                seqLong = changeEncodeKmer(seqLong, Sequence.charAt(kmer+k-1),k);
                revComplLong = changeReversedEncodeKmer(revComplLong, complementBase(Sequence.charAt(kmer+k-1)),k);
            }
            long encodededKmer = Long.compareUnsigned(seqLong, revComplLong) <= 0 ? seqLong: revComplLong;
            kMers.add(encodededKmer);
        }


        return kMers;

    }

    /**
     * gets compliment char from char
     * @param base
     * @return
     */
    public static char complementBase(char base) {
        switch (base) {
            case 'A': return 'T';
            case 'T': return 'A';
            case 'C': return 'G';
            case 'G': return 'C';
            default:
                throw new IllegalArgumentException("Invalid DNA base");
        }
    }


    /**
     * Gets reversed compliment of DNA String
     * @param SeqPiece
     * @return
     */
    public static String reversedCompliment(String SeqPiece){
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
        return reversedCompliment;
    }

    /**
     * gets new base and old encoder and creates new encoder with adding the new base and removing the last base.
     * @param oldEncodedKMer
     * @param newBase
     * @param k
     * @return
     */
    public static long changeEncodeKmer (long oldEncodedKMer, char newBase, int k) {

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


    public static long changeReversedEncodeKmer(
            long oldEncodedKMer, char newBase, int k) {

        int base;

        if (newBase == 'A') {
            base = 0;
        } else if (newBase == 'C') {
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

        long encodedKmer = (oldEncodedKMer >> 2) & mask;

        encodedKmer = encodedKmer | ((long) base << (2 * (k - 1)));

        return encodedKmer;
    }

    /**
     * creates long from sequence String
     * @param sequence
     * @return
     */
    public static long encodeKmer(String sequence) {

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
}
