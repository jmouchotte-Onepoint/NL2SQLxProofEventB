from rag.ngram.nGramPreprocessor import NGramPreprocessor
from helper.sqlHelper import SqlHelper
from utils.enumUtils import OLLAMA, SQL
from collections import Counter, defaultdict
from typing import Dict, List


class ColumnBuilder:

    def __init__(self):
        pass

    def buildWithSqlExample(examplesList: List[Dict], debug: bool=False):
        # Tracker la frequence d'apparition
        dfTracker = defaultdict(lambda: defaultdict(set))
        tableNgramTf = defaultdict(lambda: defaultdict(Counter))
        # Exploration des examples
        for example in examplesList:
            questionExample = example.get(OLLAMA.QUESTIONS.value, None)
            sqlExample = SqlHelper(example.get(SQL.SQL_KEY.value))
            listColumns = sqlExample.getListColumns()
            for fullName in listColumns:
                try:
                    schema, table, column = fullName.split(".")
                    schemaTableName = f"{schema}.{table}"
                    ngrams = NGramPreprocessor.getKeywordsFromNGrams(questionExample, (1,2))
                    for token in ngrams:
                        tableNgramTf[schemaTableName][column][token] += 1
                    for token in set(ngrams):
                        dfTracker[schemaTableName][token].add(column)
                except:
                    print(f"Error: {sqlExample.sqlCleaned} : {fullName} ")
                    continue
        if debug: 
            print(f"[build] {len(tableNgramTf)} tables indexées")
        return tableNgramTf, dfTracker
    
    def buildWithDicoEntry(dicoEntry: Dict, debug: bool=False):
        # Tracker la frequence d'apparition
        dfTracker = defaultdict(lambda: defaultdict(set))
        tableNgramTf = defaultdict(lambda: defaultdict(Counter))
        # Construction de la Map   
        for schemaName, listTable in dicoEntry.items():
            # Exploration pour chaque table
            for tableName, tableData in listTable.items():
                schemaTableName = f"{schemaName}.{tableName}"
                # Récupération Description + Nom des colonnes
                for columns in tableData[SQL.COLONNES.value]:
                    columnsName = columns[SQL.NAME.value]
                    description = f"{columns[SQL.NAME.value]} {columnsName}"
                    ngrams = NGramPreprocessor.getKeywordsFromNGrams(description, (1,2))
                    # Ajout du nom de la colonne & mots clefs associées pour renforcer
                    cleanColumnsName = columnsName.replace("_"," ")
                    for token in NGramPreprocessor.getKeywordsFromNGrams(cleanColumnsName, (1,2)):
                        tableNgramTf[schemaTableName][columnsName][token] += 1
                        dfTracker[schemaTableName][token].add(columnsName)
                    # Association & Count des tokens / tables / colonnes
                    for token in ngrams:
                        tableNgramTf[schemaTableName][columnsName][token] += 1
                    for token in set(ngrams):
                        dfTracker[schemaTableName][token].add(columnsName)
        if debug: 
            print(f"[build] {len(tableNgramTf)} tables indexées")
        return tableNgramTf, dfTracker