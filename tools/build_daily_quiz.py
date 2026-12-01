import json
from pathlib import Path

root = Path(__file__).resolve().parent.parent
content_path = root / "app" / "src" / "main" / "assets" / "content.json"
out_dir = root / "docs"
out_path = out_dir / "daily_quiz.json"

content = json.loads(content_path.read_text(encoding="utf-8"))
months = content.get("dailyQuiz", {})
if not months:
    raise SystemExit("content.json içinde dailyQuiz bulunamadı")

payload = {
    "_version": content.get("_version", 1),
    "months": months,
}

out_dir.mkdir(parents=True, exist_ok=True)
out_path.write_text(
    json.dumps(payload, ensure_ascii=False, indent=2) + "\n",
    encoding="utf-8",
)

print("Yazıldı:", out_path)
print("Sürüm:", payload["_version"])
for key, questions in months.items():
    print(f"  {key}: {len(questions)} soru")
