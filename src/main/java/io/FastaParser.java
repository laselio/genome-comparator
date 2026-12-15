package io;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;

// reads fasta files (.fasta, .fa, .fna, also zipped .gz)
// read(file)       -> one FastaRecord per sequence in the file
// readFolder(dir)  -> all fasta files in a folder at once, e.g. the 100 genomes
// forEachGenome(dir, handler) -> any number of files, one genome in memory at a time
public class FastaParser {

    public static List<FastaRecord> read(String filename) throws IOException {

        // before starting: list for finished records, current header, notepad for letters
        List<FastaRecord> records = new ArrayList<>();
        String header = null;
        StringBuilder seq = new StringBuilder();

        // open the file and read it line by line
        try (BufferedReader reader = openFile(filename)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                // step A: remove spaces and hidden line ending characters
                line = line.trim();

                // step B: empty line -> skip it
                if (line.isEmpty()) {
                    continue;
                }

                // step C: header line -> a new sequence starts
                if (line.startsWith(">")) {
                    // the previous sequence is finished, so save it
                    if (header != null) {
                        records.add(new FastaRecord(header, seq.toString().toUpperCase()));
                    }
                    // remember the new header (text after ">")
                    header = line.substring(1).trim();
                    if (header.isEmpty()) {
                        throw new IOException(filename + " line " + lineNumber + ": header is empty");
                    }
                    // clear the notepad for the new sequence
                    seq = new StringBuilder();
                }
                // step D: sequence line -> add the letters to the notepad
                else {
                    if (header == null) {
                        throw new IOException(filename + " line " + lineNumber + ": file does not start with a header");
                    }
                    seq.append(line.replaceAll("\\s", ""));
                }
            }
        }

        // after the last line: the last sequence is still in the notepad, save it too
        if (header != null) {
            records.add(new FastaRecord(header, seq.toString().toUpperCase()));
        }
        return records;
    }

    // reads ALL fasta files in a folder (also in its subfolders), one after another in a loop
    // returns: genome name -> the records of that genome
    public static Map<String, List<FastaRecord>> readFolder(String folder) throws IOException {

        // step 1: collect all fasta files in the folder and its subfolders
        List<Path> files = findFastaFiles(folder);

        // step 2: loop over the files and read each one with the normal read method
        Map<String, List<FastaRecord>> genomes = new LinkedHashMap<>();
        for (Path file : files) {
            String name = genomeName(file.getFileName().toString());
            if (genomes.containsKey(name)) {
                throw new IOException("two files for the same genome: " + name);
            }
            genomes.put(name, read(file.toString()));
        }
        return genomes;
    }

    // what to do with one genome, used by forEachGenome
    public interface GenomeHandler {
        void handle(String genomeName, List<FastaRecord> records) throws IOException;
    }

    // reads the fasta files in a folder ONE AT A TIME and gives each genome to the handler
    // only one genome is in memory at a time, so any number of files works
    // example:
    //   FastaParser.forEachGenome("similar_set/selected_100_genomes/fasta", (name, records) -> {
    //       ... use the genome here ...
    //   });
    public static void forEachGenome(String folder, GenomeHandler handler) throws IOException {
        for (Path file : findFastaFiles(folder)) {
            String name = genomeName(file.getFileName().toString());
            handler.handle(name, read(file.toString()));
            // after this the genome is not stored anywhere, so Java can free the memory
        }
    }

    // finds all fasta files in a folder and its subfolders (sorted by path)
    public static List<Path> findFastaFiles(String folder) throws IOException {
        try (Stream<Path> paths = Files.walk(Path.of(folder))) {
            return paths.filter(p -> isFastaFile(p.getFileName().toString()))
                        .sorted()
                        .toList();
        }
    }

    // only these endings count as fasta files, everything else (reports, .txt, ...) is ignored
    private static boolean isFastaFile(String fileName) {
        String name = fileName.toLowerCase();
        if (name.endsWith(".gz")) {
            name = name.substring(0, name.length() - 3);
        }
        return name.endsWith(".fasta") || name.endsWith(".fa") || name.endsWith(".fna");
    }

    // genome name from the file name:
    // "GCF_000005845.2_ASM584v2_genomic.fna" -> "GCF_000005845.2" (the NCBI accession)
    // "my_genome.fasta"                      -> "my_genome"
    static String genomeName(String fileName) {
        if (fileName.startsWith("GCF_") || fileName.startsWith("GCA_")) {
            String[] parts = fileName.split("_");
            return parts[0] + "_" + parts[1];
        }
        String name = fileName.endsWith(".gz") ? fileName.substring(0, fileName.length() - 3) : fileName;
        return name.substring(0, name.lastIndexOf('.'));
    }

    // genome files can also be zipped (.gz), then we read them through an unzipper
    private static BufferedReader openFile(String filename) throws IOException {
        InputStream in = new FileInputStream(filename);
        if (filename.endsWith(".gz")) {
            in = new GZIPInputStream(in);
        }
        return new BufferedReader(new InputStreamReader(in));
    }
}
