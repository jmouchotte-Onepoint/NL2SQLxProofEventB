from rag.ngram.nGramPreprocessor import NGramPreprocessor
from helper.sqlHelper import SqlHelper
from utils.enumUtils import SQL, OLLAMA
from collections import defaultdict
from typing import Dict, List

class TableBuilder:

    def __init__(self):
        pass

    def buildWithSqlExample(examplesList: List[Dict], debug: bool=False):
        # Tracker la frequence d'apparition
        dfTracker: Dict[str, set] = defaultdict(set)
        tableNgramTf: Dict[str, Dict[str, float]] = defaultdict(lambda: defaultdict(float))
        for example in examplesList:
            questionExample = example.get(OLLAMA.QUESTIONS.value, None)
            sqlExample = SqlHelper(example.get(SQL.SQL_KEY.value))
            listTables = sqlExample.getListTable()
            if not listTables or not sqlExample or not questionExample : 
                    continue
            # Association & Count des tokens / table
            ngrams = NGramPreprocessor.getKeywordsFromNGrams(questionExample)
            for table in listTables:
                for token in ngrams:
                    tableNgramTf[table][token] += 1
                for token in set(ngrams):
                    dfTracker[token].add(table)
            
        if debug: 
            print(f"[build] {len(tableNgramTf)} tables indexées")
        return tableNgramTf, dfTracker

    def buildWithDicoEntry(dicoEntry: Dict, debug: bool=False):
        # Tracker la frequence d'apparition
        dfTracker: Dict[str, set] = defaultdict(set)
        tableNgramTf: Dict[str, Dict[str, float]] = defaultdict(lambda: defaultdict(float))
        # Construction de la Map   
        for schemaName, listTable in dicoEntry.items():
            for tableName, tableData in listTable.items():
                description = tableData[SQL.DESCRIPTION.value]
                nGramTableKey = f"{schemaName}.{tableName}"
                # Ajout des colonnes pour les goldTable (les plus utilisées & pertinentes)
                if tableData.get(SQL.GOLD.value, False) is True: 
                    for colonne in tableData[SQL.COLONNES.value]:
                        if 'character' in colonne[SQL.TYPE.value]:
                            description += " " + colonne[SQL.NAME.value].replace("_", " ")
                # Association & Count des tokens / table
                ngrams = NGramPreprocessor.getKeywordsFromNGrams(description)
                for token in ngrams:
                    tableNgramTf[nGramTableKey][token] += 1
                for token in set(ngrams):
                    dfTracker[token].add(nGramTableKey)
    
        if debug: 
            print(f"[build] {len(tableNgramTf)} tables indexées")
        return tableNgramTf, dfTracker
