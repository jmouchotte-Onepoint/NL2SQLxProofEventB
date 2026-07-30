from utils.filesUtils import loadYaml
from helper.analysisHelper import AnalysisHelper
from rag.ragEngine import ragEngine
from llm.prompt import getSystemPrompt
from llm.ollama import generateSQLChat, generateSQLGenerate, DEFAULT_MODEL
import concurrent.futures
import datetime
import json
import os

engine = ragEngine()
analysis = AnalysisHelper()

engine.updateDico()

# Construction des Ngram
tableNgram = engine.builTableNgram()
tableColumnsNgram = engine.builColonneNgram()

# Recuperation des meilleurs resultats
goldData = loadYaml('./analyse/7_gold_examples_reformuler.yaml')
buildDico = loadYaml('./analyse/dico/buildDico.yaml')
minimalBuildDico = {}

METRICS_FILE = "./analyse/metrics_llm.json"
metrics = []


for data in goldData:
    bestTable = engine.selectBestTable(tableNgram, data['questions'])
    bestColumns = engine.selectBestColumns(tableColumnsNgram, bestTable, data['questions'])
    bestJoinsList = engine.selectBestJoins(bestTable, bestColumns)

    bestColumnsList = [x[0] for x in bestColumns]
    systemPrompt = getSystemPrompt(buildDico, bestColumnsList, bestJoinsList)

    print(systemPrompt)
    exit(-1)

    # Lancement en parallèle des deux modes
    with concurrent.futures.ThreadPoolExecutor(max_workers=2) as executor:
        futureChat = executor.submit(generateSQLChat, systemPrompt, data['questions'])
        futureGenerate = executor.submit(generateSQLGenerate, systemPrompt, data['questions'])
        sqlChat, metricsChat = futureChat.result()
        sqlGenerate, metricsGenerate = futureGenerate.result()

    print(f"Question : {data['questions']}")
    #print(f"[chat]     total={metricsChat.get('total_duration')}s  tokens={metricsChat.get('eval_count')}\n{sqlChat}")
    #print(f"[generate] total={metricsGenerate.get('total_duration')}s  tokens={metricsGenerate.get('eval_count')}\n{sqlGenerate}")
    #print("-" * 60)

    metrics.append({
        "timestamp": datetime.datetime.now().isoformat(),
        "questionId": data.get("questionId"),
        "question": data['questions'],
        "model": DEFAULT_MODEL,
        "expected_sql": data.get("sql"),
        "chat": {"sql": sqlChat, **metricsChat},
        "generate": {"sql": sqlGenerate, **metricsGenerate},
    })

# Sauvegarde des métriques (ajout incrémental si le fichier existe déjà)
existing = []
if os.path.exists(METRICS_FILE):
    with open(METRICS_FILE, "r", encoding="utf-8") as f:
        existing = json.load(f)

existing.extend(metrics)

with open(METRICS_FILE, "w", encoding="utf-8") as f:
    json.dump(existing, f, ensure_ascii=False, indent=2)