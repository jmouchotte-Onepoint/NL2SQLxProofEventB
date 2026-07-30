import json
import urllib.request
import urllib.error
from utils.enumUtils import OLLAMA_METRICS


OLLAMA_BASE_URL = "http://localhost:11434"
DEFAULT_MODEL = "qwen3.5:9b"

MAX_TOKENS = 1024
REQUEST_TIMEOUT = 120
_SPEED_OPTIONS = {"temperature": 0, "num_predict": MAX_TOKENS}
_NS = 1_000_000_000


def _ns(value) -> str | None:
    """Convertit des nanosecondes en secondes formatées (str)."""
    return None if value is None else f"{value / _NS:.2f}"


def _cleanSQL(raw: str) -> str:
    """Supprime les balises <think>, les blocs markdown ```sql``` et le whitespace inutile."""
    import re
    raw = re.sub(r"<think>.*?</think>", "", raw, flags=re.DOTALL)
    raw = re.sub(r"```[a-zA-Z]*\n?", "", raw)
    return raw.strip()


def _extractMetrics(jsonResponse: dict, isTimeout: bool) -> dict:
    return {
        OLLAMA_METRICS.TIMEOUT.value: isTimeout,
        OLLAMA_METRICS.TOTAL_DURATION.value: _ns(jsonResponse.get(OLLAMA_METRICS.TOTAL_DURATION.value)),
        OLLAMA_METRICS.LOAD_DURATION.value: _ns(jsonResponse.get(OLLAMA_METRICS.LOAD_DURATION.value)),
        OLLAMA_METRICS.PROMPT_EVAL_COUNT.value: jsonResponse.get(OLLAMA_METRICS.PROMPT_EVAL_COUNT.value),
        OLLAMA_METRICS.PROMPT_EVAL_DURATION.value: _ns(jsonResponse.get(OLLAMA_METRICS.PROMPT_EVAL_DURATION.value)),
        OLLAMA_METRICS.EVAL_COUNT.value: jsonResponse.get(OLLAMA_METRICS.EVAL_COUNT.value),
        OLLAMA_METRICS.EVAL_DURATION.value: _ns(jsonResponse.get(OLLAMA_METRICS.EVAL_DURATION.value)),
    }


def _post(url: str, payload: dict) -> dict:
    data = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(
        url,
        data=data,
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=REQUEST_TIMEOUT) as response:
        return json.loads(response.read().decode("utf-8"))


def generateSQLChat(systemPrompt: str, question: str, model: str = DEFAULT_MODEL) -> tuple:
    payload = {
        "model": model,
        "messages": [
            {"role": "system", "content": systemPrompt},
            {"role": "user", "content": f"Génère moi une requête SQL pour la question suivante : {question}"},
        ],
        "stream": False,
        "think": False,
        "options": _SPEED_OPTIONS,
    }
    try:
        body = _post(f"{OLLAMA_BASE_URL}/api/chat", payload)
        return _cleanSQL(body["message"]["content"]), _extractMetrics(body, False)
    except (urllib.error.URLError, TimeoutError) as e:
        return "", _extractMetrics({}, True)


def generateSQLGenerate(systemPrompt: str, question: str, model: str = DEFAULT_MODEL) -> tuple:
    prompt = (
        f"{systemPrompt}\n\n"
        f"Génère moi une requête SQL pour la question suivante : {question}\n\n"
        "SQL:"
    )
    payload = {
        "model": model,
        "prompt": prompt,
        "stream": False,
        "think": False,
        "options": _SPEED_OPTIONS,
    }
    try:
        body = _post(f"{OLLAMA_BASE_URL}/api/generate", payload)
        return _cleanSQL(body["response"]), _extractMetrics(body, False)
    except (urllib.error.URLError, TimeoutError):
        return "", _extractMetrics({}, True)
