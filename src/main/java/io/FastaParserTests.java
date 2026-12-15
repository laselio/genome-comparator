package io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

public class FastaParserTests {

    @TempDir
    Path tempDir;

    // writes text into a temporary file and returns its path
    private String makeFile(String text) throws IOException {
        Path file = tempDir.resolve("test.fasta");
        Files.writeString(file, text);
        return file.toString();
    }

    @Test
    public void readsOneSequence() throws IOException {
        List<FastaRecord> records = FastaParser.read(makeFile(">seq1 test\nACGT\n"));
        assertEquals(1, records.size());
        assertEquals("seq1", records.getFirst().getIdentifier());
        assertEquals("seq1 test", records.getFirst().getHeader());
        assertEquals("ACGT", records.getFirst().getSequence());
    }

    @Test
    public void readsMultipleSequences() throws IOException {
        List<FastaRecord> records = FastaParser.read(makeFile(">a\nAAA\n>b\nCCC\n"));
        assertEquals(2, records.size());
        assertEquals("b", records.get(1).getIdentifier());
        assertEquals("CCC", records.get(1).getSequence());
    }

    @Test
    public void joinsSequenceOverManyLines() throws IOException {
        List<FastaRecord> records = FastaParser.read(makeFile(">a\nACGT\nTTGG\nCC\n"));
        assertEquals("ACGTTTGGCC", records.getFirst().getSequence());
    }

    @Test
    public void skipsEmptyLines() throws IOException {
        List<FastaRecord> records = FastaParser.read(makeFile("\n>a\nAC\n\nGT\n\n"));
        assertEquals(1, records.size());
        assertEquals("ACGT", records.getFirst().getSequence());
    }

    @Test
    public void handlesWindowsLineEndings() throws IOException {
        List<FastaRecord> records = FastaParser.read(makeFile(">a\r\nACGT\r\nAC\r\n"));
        assertEquals("ACGTAC", records.getFirst().getSequence());
    }

    @Test
    public void makesSequenceUppercase() throws IOException {
        List<FastaRecord> records = FastaParser.read(makeFile(">a\nacgt\n"));
        assertEquals("ACGT", records.getFirst().getSequence());
    }

    @Test
    public void emptyFileGivesNoRecords() throws IOException {
        assertTrue(FastaParser.read(makeFile("")).isEmpty());
    }

    @Test
    public void readsGzFile() throws IOException {
        File file = tempDir.resolve("test.fna.gz").toFile();
        try (OutputStream out = new GZIPOutputStream(new FileOutputStream(file))) {
            out.write(">a\nACGT\n".getBytes());
        }
        assertEquals("ACGT", FastaParser.read(file.getPath()).getFirst().getSequence());
    }

    @Test
    public void missingHeaderThrows() {
        assertThrows(IOException.class, () -> FastaParser.read(makeFile("ACGT\n")));
    }

    @Test
    public void emptyHeaderThrows() {
        assertThrows(IOException.class, () -> FastaParser.read(makeFile(">\nACGT\n")));
    }

    @Test
    public void readsExampleGenome() throws IOException {
        // chromosome + plasmid, 80 letters per line
        List<FastaRecord> records = FastaParser.read("src/test/resources/fasta/example2_genome.fna");
        assertEquals(2, records.size());
        assertEquals("NZ_CP000001.1", records.getFirst().getIdentifier());
        assertEquals(400, records.getFirst().getSequence().length());
        assertEquals(120, records.get(1).getSequence().length());
    }

    @Test
    public void brokenExampleThrows() {
        assertThrows(IOException.class, () -> FastaParser.read("src/test/resources/fasta/example4_broken.fasta"));
    }

    @Test
    public void readsAllFilesInFolder() throws IOException {
        Files.writeString(tempDir.resolve("genomeA.fasta"), ">a1\nAAA\n>a2\nCC\n");
        Files.writeString(tempDir.resolve("genomeB.fna"), ">b1\nGGG\n");
        Files.writeString(tempDir.resolve("notes.txt"), "not a fasta file");

        Map<String, List<FastaRecord>> genomes = FastaParser.readFolder(tempDir.toString());
        assertEquals(2, genomes.size());
        assertEquals(2, genomes.get("genomeA").size());
        assertEquals("GGG", genomes.get("genomeB").getFirst().getSequence());
    }

    @Test
    public void readsFilesInSubfolders() throws IOException {
        // NCBI layout: one subfolder per genome
        Path sub = Files.createDirectories(tempDir.resolve("GCF_000001.1"));
        Files.writeString(sub.resolve("GCF_000001.1_ASM1v1_genomic.fna"), ">x\nACGT\n");

        Map<String, List<FastaRecord>> genomes = FastaParser.readFolder(tempDir.toString());
        assertEquals(1, genomes.size());
        assertEquals("ACGT", genomes.get("GCF_000001.1").getFirst().getSequence());
    }

    @Test
    public void forEachGenomeGivesEveryGenomeOnce() throws IOException {
        Files.writeString(tempDir.resolve("genomeA.fasta"), ">a1\nAAA\n");
        Files.writeString(tempDir.resolve("genomeB.fasta"), ">b1\nCCCC\n");
        Files.writeString(tempDir.resolve("genomeC.fasta"), ">c1\nGG\n");

        List<String> names = new ArrayList<>();
        List<Integer> lengths = new ArrayList<>();
        FastaParser.forEachGenome(tempDir.toString(), (name, records) -> {
            names.add(name);
            lengths.add(records.getFirst().getSequence().length());
        });

        assertEquals(List.of("genomeA", "genomeB", "genomeC"), names);
        assertEquals(List.of(3, 4, 2), lengths);
    }

    @Test
    public void emptyFolderGivesNoGenomes() throws IOException {
        assertTrue(FastaParser.readFolder(tempDir.toString()).isEmpty());
    }

    @Test
    public void genomeNameFromFileName() {
        assertEquals("GCF_000005845.2", FastaParser.genomeName("GCF_000005845.2_ASM584v2_genomic.fna"));
        assertEquals("my_genome", FastaParser.genomeName("my_genome.fasta"));
        assertEquals("my_genome", FastaParser.genomeName("my_genome.fna.gz"));
    }

    @Test
    public void findsAll100SimilarGenomes() throws IOException {
        // Leo's 100 selected genomes (skipped if the data is not there)
        // only counts the files, reading all 100 would need too much memory for a test
        String folder = "similar_set/selected_100_genomes/fasta";
        assumeTrue(new File(folder).exists(), "genome data not available");

        assertEquals(100, FastaParser.findFastaFiles(folder).size());
    }

    @Test
    public void readsRealGenomeFromSimilarSet() throws IOException {
        // one real genome from the similar set (skipped if the data is not there)
        String file = "similar_set/ncbi_dataset/ncbi_dataset/data/GCF_003935895.2/GCF_003935895.2_ASM393589v2_genomic.fna";
        assumeTrue(new File(file).exists(), "genome data not available");

        List<FastaRecord> records = FastaParser.read(file);
        assertFalse(records.isEmpty());
        for (FastaRecord record : records) {
            assertTrue(record.getSequence().matches("[ACGTNRYKMSWBDHV]*"),
                    "unexpected letter in " + record.getIdentifier());
        }
    }
}
