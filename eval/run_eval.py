import json
import sys
import urllib.request
from pathlib import Path

API_URL = "http://localhost:8080/api/analyses"
DATASET_PATH = Path(__file__).parent / "dataset.json"

def norm(s: str) -> str:
    return " ".join(s.lower().strip().split())

def analyze(resume_text: str, jd: str) -> dict:
    payload = json.dumps({"resumeText": resume_text, "jobDescription": jd}).encode("utf-8")
    req = urllib.request.Request(
        API_URL,
        data=payload,
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=60) as resp:
        return json.loads(resp.read().decode("utf-8"))

def main():
    label = sys.argv[1] if len(sys.argv) > 1 else "v1"
    pairs = json.loads(DATASET_PATH.read_text(encoding="utf-8"))

    total_tp = total_fp = total_fn = 0
    print(f"\n### Eval Run: {label}\n")
    print("| Pair | TP | FP | FN | Precision | Recall | fitScore | Missed (FN) | Extra (FP) |")
    print("|---|---:|---:|---:|---:|---:|---:|---|---|")

    for p in pairs:
        resp = analyze(p["resumeText"], p["jobDescription"])
        result = resp["result"]
        predicted = {norm(s["name"]) for s in result["skills"]}
        expected = {norm(s) for s in p["expectedSkills"]}

        tp = len(predicted & expected)
        fp = len(predicted - expected)
        fn = len(expected - predicted)
        total_tp += tp
        total_fp += fp
        total_fn += fn

        prec = tp / (tp + fp) if (tp + fp) else 0.0
        rec = tp / (tp + fn) if (tp + fn) else 0.0
        missed = ", ".join(sorted(expected - predicted)) or "-"
        extra = ", ".join(sorted(predicted - expected)) or "-"
        print(f"| {p['id']} | {tp} | {fp} | {fn} | {prec:.2f} | {rec:.2f} | {result['fitScore']} | {missed} | {extra} |")

    micro_p = total_tp / (total_tp + total_fp) if (total_tp + total_fp) else 0.0
    micro_r = total_tp / (total_tp + total_fn) if (total_tp + total_fn) else 0.0
    micro_f1 = 2 * micro_p * micro_r / (micro_p + micro_r) if (micro_p + micro_r) else 0.0
    print(f"\n**Summary ({label})**: Precision = `{micro_p:.3f}`, Recall = `{micro_r:.3f}`, F1 = `{micro_f1:.3f}` "
          f"(TP={total_tp}, FP={total_fp}, FN={total_fn})")

if __name__ == "__main__":
    main()