import csv
from collections import defaultdict
import matplotlib.pyplot as plt

data = defaultdict(lambda: {"r": [], "w": [], "t": []})

with open("results.csv") as f:
    reader = csv.DictReader(f)
    for row in reader:
        key = (row["impl"], int(row["cost_us"]))
        data[key]["r"].append(int(row["readers"]))
        data[key]["w"].append(int(row["writers"]))
        data[key]["t"].append(float(row["time_ms"]))

impls = ["Coarse", "Fine", "RW"]
costs = sorted({cost for (_, cost) in data.keys()})

for cost in costs:
    fig = plt.figure(figsize=(15, 5))
    fig.suptitle(f"Czas wykonania w zależności od liczby wątków (koszt = {cost} us)")

    for i, impl in enumerate(impls, 1):
        ax = fig.add_subplot(1, 3, i, projection="3d")
        d = data[(impl, cost)]
        ax.plot_trisurf(d["r"], d["w"], d["t"], cmap="viridis", edgecolor="none")
        ax.set_title(impl)
        ax.set_xlabel("Czytelnicy")
        ax.set_ylabel("Pisarze")
        ax.set_zlabel("Czas [ms]")

    plt.tight_layout()
    plt.savefig(f"wykres_3d_{cost}us.png", dpi=150)

plt.show()