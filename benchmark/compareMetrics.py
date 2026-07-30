import json
import os
import sys

METRICS_FILE = "./analyse/metrics_llm.json"
TMP_DIR = "./tmp"
SEPARATOR = "═" * 80


def _block(title: str, sql: str, width: int = 80) -> str:
    lines = [f"┌─ {title} {'─' * (width - len(title) - 4)}┐"]
    for line in (sql or "(vide)").splitlines():
        # Découpe les lignes trop longues
        while len(line) > width - 4:
            lines.append(f"│  {line[:width - 4]}  │")
            line = line[width - 4:]
        lines.append(f"│  {line:<{width - 4}}│")
    lines.append(f"└{'─' * (width - 2)}┘")
    return "\n".join(lines)


def _metrics_line(m: dict) -> str:
    if m.get("timeout"):
        return "  ⚠ TIMEOUT"
    parts = []
    if m.get("total_duration"):
        parts.append(f"total={m['total_duration']}s")
    if m.get("eval_count"):
        parts.append(f"tokens={m['eval_count']}")
    if m.get("prompt_eval_count"):
        parts.append(f"prompt_tokens={m['prompt_eval_count']}")
    return "  " + "  |  ".join(parts) if parts else ""


def exportToFiles(entries: list, question_id: int | None = None):
    os.makedirs(TMP_DIR, exist_ok=True)
    exported = 0

    for entry in entries:
        qid = entry.get("questionId")
        if question_id is not None and qid != question_id:
            continue

        path = os.path.join(TMP_DIR, f"q{qid}.sql")
        chat = entry.get("chat", {})
        generate = entry.get("generate", {})

        content = (
            f"-- {'=' * 76}\n"
            f"-- Question #{qid} | {entry.get('model')} | {entry.get('timestamp', '')}\n"
            f"-- {'=' * 76}\n"
            f"-- {entry.get('question', '').strip()}\n\n"

            f"-- {'─' * 76}\n"
            f"-- EXPECTED\n"
            f"-- {'─' * 76}\n"
            f"{entry.get('expected_sql') or ''}\n\n"

            f"-- {'─' * 76}\n"
            f"-- CHAT     {_metrics_line(chat)}\n"
            f"-- {'─' * 76}\n"
            f"{chat.get('sql') or ''}\n\n"

            f"-- {'─' * 76}\n"
            f"-- GENERATE {_metrics_line(generate)}\n"
            f"-- {'─' * 76}\n"
            f"{generate.get('sql') or ''}\n"
        )

        with open(path, "w", encoding="utf-8") as f:
            f.write(content)

        print(f"  → {path}")
        exported += 1

    print(f"\n{exported} question(s) exportée(s) dans {TMP_DIR}/")


def display(entries: list, question_id: int | None = None):
    for entry in entries:
        qid = entry.get("questionId")
        if question_id is not None and qid != question_id:
            continue

        print(f"\n{SEPARATOR}")
        print(f"  Question #{qid}  [{entry.get('model')}]  {entry.get('timestamp', '')}")
        print(SEPARATOR)
        print(f"\n{entry.get('question', '').strip()}\n")

        print(_block("EXPECTED", entry.get("expected_sql", "")))
        print()
        print(_block("CHAT      " + _metrics_line(entry.get("chat", {})), entry["chat"].get("sql", "")))
        print()
        print(_block("GENERATE  " + _metrics_line(entry.get("generate", {})), entry["generate"].get("sql", "")))
        print()


def main():
    with open(METRICS_FILE, "r", encoding="utf-8") as f:
        entries = json.load(f)

    # Optionnel : filtrer par questionId passé en argument
    # ex: python3 compareMetrics.py 0
    qid = int(sys.argv[1]) if len(sys.argv) > 1 else None

    display(entries, question_id=qid)
    print(f"{SEPARATOR}\n{len(entries)} entrée(s) dans le fichier.\n")
    exportToFiles(entries, question_id=qid)


if __name__ == "__main__":
    main()
