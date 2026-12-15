"""Check coverage of lines added since the base and export per-file metrics."""
import csv
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

def git(*args):
    return subprocess.check_output(["git", *args], encoding="utf-8")

base = sys.argv[1] if len(sys.argv) > 1 else "lab2"
report = ET.parse("target/site/jacoco/jacoco.xml")
new = hit = 0
with open("target/quality.csv", "w", newline="", encoding="utf-8") as file:
    writer = csv.writer(file)
    writer.writerow("file changes complexity hotspot max_method methods lines covered physical".split())
    for pkg in report.findall("package"):
        for src in pkg.findall("sourcefile"):
            name = src.get("name")
            path = Path("src/main/java", pkg.get("name"), name)
            changes = len(git("log", "--follow", "--no-merges", "--format=%H", "--", str(path)).splitlines())
            methods = [m for cl in pkg.findall("class") if cl.get("sourcefilename") == name
                       for m in cl.findall("method/counter[@type='COMPLEXITY']")]
            cc = [int(m.get("covered")) + int(m.get("missed")) for m in methods]
            diff = git("diff", "-U0", base, "--", str(path))
            added = set()
            for start, count in re.findall(r"^@@ .*?\+(\d+)(?:,(\d+))? @@", diff, re.M):
                added.update(range(int(start), int(start) + int(count or 1)))
            lines = {int(l.get("nr")): int(l.get("ci")) > 0 for l in src.findall("line")}
            new += len(added & lines.keys())
            hit += sum(lines[i] for i in added & lines.keys())
            writer.writerow([name, changes, sum(cc), changes * sum(cc), max(cc, default=0),
                             len(cc), len(lines), sum(lines.values()), len(path.read_text(encoding="utf-8").splitlines())])
print(f"New executable lines covered: {hit}/{new}")
summary = os.environ.get("GITHUB_STEP_SUMMARY")
if summary:
    suites = [ET.parse(p).getroot() for p in Path("target/surefire-reports").glob("TEST-*.xml")]
    counts = {key: sum(int(s.get(key)) for s in suites)
              for key in ("tests", "failures", "errors", "skipped")}
    counter = report.find("counter[@type='LINE']")
    covered = int(counter.get("covered"))
    total = covered + int(counter.get("missed"))
    changed = f"{hit}/{new} ({hit / new:.1%})" if new else "Нет новых исполняемых строк"
    with open(summary, "a", encoding="utf-8") as out:
        print("## Проверка TaskTracker", file=out)
        print("| Показатель | Результат |\n|---|---|", file=out)
        print(f"| Тесты | {counts['tests']} |", file=out)
        print(f"| Ошибки и падения | {counts['errors'] + counts['failures']} |", file=out)
        print(f"| Пропущено | {counts['skipped']} |", file=out)
        print(f"| Покрытие строк | {covered}/{total} ({covered / total:.2%}) |", file=out)
        print(f"| Новые строки | {changed} |", file=out)
    if not counts["tests"] or counts["skipped"]:
        sys.exit("Expected a complete test run with PostgreSQL")
if new and hit / new < 0.8:
    sys.exit("New line coverage below 80%")
