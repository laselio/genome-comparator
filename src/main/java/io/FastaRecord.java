package io;

// One sequence from a FASTA file: the header line and the sequence
public class FastaRecord {

    private final String header;
    private final String sequence;

    public FastaRecord(String header, String sequence) {
        this.header = header;
        this.sequence = sequence;
    }

    // the identifier is the first word of the header, e.g. "NZ_CP020388.1"
    public String getIdentifier(){
        return header.split("\\s+")[0];
    }

    public String getSequence(){
        return sequence;
    }

    // the full header line without ">", e.g. "NZ_CP020388.1 Pluralibacter gergoviae ..."
    public String getHeader(){
        return header;
    }
}
