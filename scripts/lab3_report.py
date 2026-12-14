"""Regenerate the hot-spot chart and verify the lab measurements."""
import csv
import json
from pathlib import Path
from statistics import mean

folder = Path(__file__).resolve().parents[1] / "docs/03-quality"
data = folder / "data"
def rows(name):
    with (data / name).open(encoding="utf-8-sig") as file:
        return list(csv.DictReader(file))

for name in ["before.csv", "after.csv"]:
    files = rows(name)
    def total(key):
        return sum(int(r[key]) for r in files)
    print(name, total("physical"), total("complexity") / total("methods"),
          max(int(r["max_method"]) for r in files), total("covered"), total("lines"))

svg = ['<svg xmlns="http://www.w3.org/2000/svg" width="780" height="420" viewBox="0 0 780 420">',
       '<rect width="780" height="420" fill="#fafbff"/>',
       '<g font-family="Arial,sans-serif" fill="#192d47" font-size="15">',
       '<text x="35" y="33" font-weight="bold" font-size="20">TaskTracker · До рефакторинга</text>',
       '<text x="35" y="65">Сумма сложностей методов</text>']
for y in range(0, 13, 2):
    pos = 350 - 22*y
    svg.append(f'<path d="M75 {pos}H745" stroke="#d4ddea"/><text x="46" y="{pos+5}">{y}</text>')
for x in range(6):
    svg.append(f'<text x="{70+112*x}" y="373">{x}</text>')
svg.append('<text x="280" y="403">Число коммитов с изменениями</text>')
groups = {}
for r in rows("before.csv"):
    groups.setdefault((int(r["changes"]), int(r["complexity"])), []).append(r["file"][:-5])
for (freq, cc), names in groups.items():
    x,y = 75 + 112*freq, 350 - 22*cc
    label = " / ".join(names) + f" · {freq*cc}"
    color = "#c1471e" if freq*cc >= 20 else "#1b7496"
    svg.append(f'<circle cx="{x}" cy="{y}" r="6" fill="{color}"/>')
    svg.append(f'<text x="{x+14}" y="{y+5}">{label}</text>')
(folder / "hotspots.svg").write_text("\n".join(svg + ["</g></svg>"]), encoding="utf-8")

times = []
for name in ["before", "after"]:
    m = json.loads((data / (name+".json")).read_bytes())["metrics"]
    assert m["http_req_failed"]["value"] == 0 and m["dropped_iterations"]["count"] == 0
    print(name, m["http_reqs"], m["http_req_duration"])
    times.append(m["http_req_duration"]["avg"])
sql = [mean(float(r["ms"]) for r in rows("sql.csv") if r["mode"] == mode)
       for mode in ["off", "on"]]
p, k = sql[0] / times[0], sql[0] / sql[1]
print("SQL", sql, "fraction", p, "speedup", k, "Amdahl", 1/(1-p+p/k), "observed", times[0]/times[1])
