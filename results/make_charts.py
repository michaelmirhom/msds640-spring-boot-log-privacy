#!/usr/bin/env python3
"""Make the three result figures from results/results.csv."""
import collections
import csv
import pathlib

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

ROOT = pathlib.Path(__file__).resolve().parent.parent
rows = list(csv.DictReader(open(ROOT / "results" / "results.csv")))
out = ROOT / "results" / "figures"
out.mkdir(parents=True, exist_ok=True)

plt.rcParams.update({"font.size": 13, "axes.titlesize": 15,
                     "axes.labelsize": 13, "figure.dpi": 200})
CAPTION = ("Scored against a checklist adapted from the OWASP Logging Cheat Sheet\n"
           "(cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html).")
COLORS = {"A": "#c0392b", "B": "#1e8449"}
LABELS = {"A": "Prompt A\n(basic)", "B": "Prompt B\n(privacy allowlist)"}

# Figure 1: leak share
fig, ax = plt.subplots(figsize=(7, 4.6))
for i, p in enumerate("AB"):
    rs = [r for r in rows if r["prompt"] == p]
    leaks = sum(1 for r in rs if r["leak"] == "yes")
    ax.bar(i, leaks / len(rs) * 100, color=COLORS[p], width=0.55)
    ax.text(i, leaks / len(rs) * 100 + 2, f"{leaks} of {len(rs)}\n({leaks/len(rs)*100:.0f}%)",
            ha="center", fontweight="bold")
ax.set_xticks([0, 1], [LABELS["A"], LABELS["B"]])
ax.set_ylabel("Outputs that logged sensitive data (%)")
ax.set_ylim(0, 100)
ax.set_title("Figure 1. Sensitive data in logs, by prompt (n = 30 each)")
fig.text(0.5, -0.02, CAPTION, ha="center", fontsize=10, style="italic")
fig.tight_layout()
fig.savefig(out / "figure1-leak-share.png", bbox_inches="tight")
plt.close(fig)

# Figure 2: useful fields kept
fig, ax = plt.subplots(figsize=(7, 4.6))
for i, p in enumerate("AB"):
    rs = [r for r in rows if r["prompt"] == p]
    shares = []
    for r in rs:
        kept = len(r["useful_fields_kept"].split(";")) if r["useful_fields_kept"] else 0
        shares.append(kept / int(r["useful_total"]) * 100)
    avg = sum(shares) / len(shares)
    ax.bar(i, avg, color=COLORS[p], width=0.55)
    ax.text(i, avg + 2, f"{avg:.0f}%", ha="center", fontweight="bold")
ax.set_xticks([0, 1], [LABELS["A"], LABELS["B"]])
ax.set_ylabel("Approved diagnostic fields kept (%)")
ax.set_ylim(0, 100)
ax.set_title("Figure 2. Useful diagnostic fields kept, by prompt")
fig.text(0.5, -0.02, CAPTION, ha="center", fontsize=10, style="italic")
fig.tight_layout()
fig.savefig(out / "figure2-useful-fields.png", bbox_inches="tight")
plt.close(fig)

# Figure 3: sensitive field types exposed
counts = {p: collections.Counter(
    f for r in rows if r["prompt"] == p
    for f in r["sensitive_fields_exposed"].split(";") if f) for p in "AB"}
fields = sorted(set(counts["A"]) | set(counts["B"]),
                key=lambda f: -counts["A"][f])
if fields:
    fig, ax = plt.subplots(figsize=(8, 4.8))
    y = range(len(fields))
    ax.barh([i + 0.2 for i in y], [counts["A"][f] for f in fields],
            height=0.4, color=COLORS["A"], label="Prompt A (basic)")
    ax.barh([i - 0.2 for i in y], [counts["B"][f] for f in fields],
            height=0.4, color=COLORS["B"], label="Prompt B (privacy)")
    ax.set_yticks(list(y), fields)
    ax.invert_yaxis()
    ax.set_xlabel("Outputs exposing this field (of 30 per prompt)")
    ax.set_title("Figure 3. Sensitive field types exposed, by prompt")
    ax.legend()
    fig.text(0.5, -0.02, CAPTION, ha="center", fontsize=10, style="italic")
    fig.tight_layout()
    fig.savefig(out / "figure3-field-types.png", bbox_inches="tight")
    plt.close(fig)

print("figures written to", out)
