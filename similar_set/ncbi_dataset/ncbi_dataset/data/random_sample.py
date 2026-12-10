import json
import random
import shutil
from pathlib import Path

# authors: Leo Lou Siggelkow with AI Assitent Copilot 365

# Paths
report_file = "assembly_data_report.jsonl"
genome_dir = Path("ncbi_dataset/data")
output_dir = Path("selected_100_genomes")

# Initialise
N = 100
random.seed(42)

output_dir.mkdir(exist_ok=True)

# Read all assemblies
assemblies = []
with open(report_file) as f:
    for line in f:
        record = json.loads(line)
        if record["assemblyInfo"]["assemblyLevel"] == "Complete Genome":
            assemblies.append(record["accession"])
print(len(assemblies))

# Randomly select 100
selected = random.sample(assemblies, min(N, len(assemblies)))

# Save chosen accessions
with open(output_dir / "selected_accessions.txt", "w") as f:
    f.write("\n".join(selected))

# Copy matching FASTA files
for acc in selected:
    matches = list(genome_dir.rglob(f"*{acc}*_genomic.fna"))

    for fasta in matches:
        shutil.copy2(fasta, output_dir / fasta.name)

print(f"Selected {len(selected)} genomes.")

with open(report_file) as fin, open(output_dir / "assembly_data_report.jsonl", "w") as fout:
    taxids = set()
    for line in fin:
        record = json.loads(line)
        if record["accession"] in selected:
            fout.write(line)
            try:
                taxid = record["organism"]["taxId"]
                taxids.add(str(taxid))
            except KeyError:
             continue

    with open(output_dir / "taxids.txt", "w") as out:
        for taxid in sorted(taxids, key=int):
            out.write(f"{taxid}\n")

    print(f"Wrote {len(taxids)} TaxIDs to taxids.txt")



