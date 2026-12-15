import json
import random
import shutil
from pathlib import Path

# authors: Leo Lou Siggelkow with AI Assitent Copilot 365

# Paths (relative to this script so it works regardless of CWD)
BASE = Path(__file__).resolve().parent
report_file = BASE / "assembly_data_report.jsonl"
genome_dir = BASE  # FASTAs live in <data>/<accession>/*_genomic.fna
output_dir = BASE / "selected_100_genomes"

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
missing = []
for acc in selected:
    matches = list(genome_dir.rglob(f"*{acc}*_genomic.fna"))
    if not matches:
        missing.append(acc)
        continue

    for fasta in matches:
        shutil.copy2(fasta, output_dir / fasta.name)

if missing:
    print(
        f"Warning: no FASTA found for {len(missing)} accessions "
        f"(first few: {missing[:5]})"
    )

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



