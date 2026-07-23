from typing import Dict, Iterable, List
import yaml, os, csv

# Lecture du fichier pour les 100 Requêtes
def loadYaml(yamlPath: str) -> List[Dict]:
    with open(yamlPath, "r", encoding="utf-8") as f:
        data = yaml.safe_load(f)
    return data 

def writeRowCsv(csvPath: str,header: List[str], data: Iterable):
    file_exists = os.path.exists(csvPath)
    # Mode append pour ne pas écraser le fichier
    with open(csvPath, 'a', newline='', encoding='utf-8') as csvfile:
        writer = csv.writer(csvfile, delimiter=';')

        # Si le fichier n'existe pas et qu'on a un header → on l'écrit
        if not file_exists and header:
            writer.writerow(header)

        # Écriture des données
        writer.writerow(data)

def deleteFile(path: str):
    if os.path.exists(path):
        os.remove(path)
        
def writeYamlFile(path: str, data: dict):
    with open(path, "w" , encoding="utf-8") as f:
        yaml.dump(data, f, default_flow_style=False, allow_unicode=True, sort_keys=False)