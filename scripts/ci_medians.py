"""Recompute the Lab 2 table from exported GitHub Actions job timings."""
import csv
from collections import defaultdict
from pathlib import Path
from statistics import median

source = Path(__file__).resolve().parents[1] / "docs/02-pipeline/runs.csv"
groups = defaultdict(list)
with source.open(encoding="utf-8", newline="") as stream:
    for row in csv.DictReader(stream):
        assert int(row["total"]) == max(int(row["verify_end"]), int(row["image_end"]))
        groups[row["sha"]].append(row)

fields = ["dependencies", "checks", "tests", "docker", "total"]
print("SHA n", *fields)
for sha, runs in groups.items():
    print(sha, len(runs), *(median(int(r[k]) for r in runs) for k in fields))
totals = [median(int(r["total"]) for r in runs) for runs in groups.values()]
print(f"Reduction: {1 - totals[-1] / totals[0]:.1%}")
