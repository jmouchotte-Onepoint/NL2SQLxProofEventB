from typing import Dict
from helper.sqlHelper import SqlHelper
from utils.enumUtils import SQL, METRICS, OLLAMA
from utils.filesUtils import writeRowCsv, deleteFile

class AnalysisHelper():

    def __init__(self):
        self.tableResults = []
        self.columnResults = []
        pass
    
    def compareGoldToSql(self, goldData: Dict, seletedTable: Dict=None, selectedColumns: Dict=None):
        if seletedTable is not None:
            self.tableResults += [self.compare(goldData, seletedTable, SQL.TABLE.value)]
        if selectedColumns is not None:
            self.columnResults += [self.compare(goldData, selectedColumns, SQL.COLONNES.value)]

    def saveCompareGoldToSQl(self, tableResults: Dict=None, columnResults: Dict=None, path="."):
        if tableResults is not None: self.saveResults(path, tableResults, SQL.TABLE.value)
        if columnResults is not None: self.saveResults(path, columnResults, SQL.COLONNES.value)

    def compare(self, goldData: Dict, seletedTable: Dict, keywords: SQL):
        goldRequest = SqlHelper(goldData.get(SQL.SQL_KEY.value))
        
        goldValue = set()
        if keywords == SQL.TABLE.value:
            goldValue = set(goldRequest.getListTable())
        elif keywords == SQL.COLONNES.value:
            goldValue = set(goldRequest.getListColumns())

        question = goldData.get(OLLAMA.QUESTIONS.value)
        questionId = goldData.get(OLLAMA.QUESTION_ID.value)
        jsonAnalysis = {OLLAMA.QUESTIONS.value: question,
                            OLLAMA.QUESTION_ID.value: questionId,
                            METRICS.NAME.value: [],
                            METRICS.TOTAL.value: None}
        onlyLlm = 0
        exactMacth = 0
        expectedResults = len(goldValue)
        for name, score in seletedTable:
            templateJson = self.getJsonTableMatching(name)
            templateJson[METRICS.SCORE.value] = score
            if name in goldValue:
                exactMacth += 1
                templateJson[METRICS.EXACT.value] = True
                goldValue.remove(name)
            else:
                onlyLlm += 1
                templateJson[METRICS.ONLY_LLM.value] = True
            jsonAnalysis[METRICS.NAME.value].append(templateJson)

        for name in goldValue:
            templateJson = self.getJsonTableMatching(name)
            templateJson[METRICS.ONLY_GOLD.value] = True
            jsonAnalysis[METRICS.NAME.value].append(templateJson)
        
        jsonAnalysis[METRICS.TOTAL.value] = {
            METRICS.EXCPECTED.value: expectedResults,
            METRICS.EXACT.value: exactMacth,
            METRICS.ONLY_GOLD.value: len(goldValue),
            METRICS.ONLY_LLM.value: onlyLlm,
            METRICS.SCORE.value: round(exactMacth / (expectedResults + onlyLlm + len(goldValue)), 3)
        }   
        return jsonAnalysis  

    def saveResults(self, path: str, jsonResults: Dict, keywords: str):
        scorePath = f"{path}/{keywords}_score.csv"
        scoreDetailsPath = f"{path}/{keywords}_details.csv"
        # Suppression des anciens fichier
        deleteFile(scorePath)
        deleteFile(scoreDetailsPath)
        # Ecriture des nouveaux
        for value in jsonResults:
             totalScore = {OLLAMA.QUESTION_ID.value: value.get(OLLAMA.QUESTION_ID.value)} | value.get(METRICS.TOTAL.value)
             writeRowCsv(scorePath, totalScore.keys(), totalScore.values())
             for metrics in value.get(METRICS.NAME.value):
                fullJson = {OLLAMA.QUESTION_ID.value: value.get(OLLAMA.QUESTION_ID.value)} | metrics
                writeRowCsv(scoreDetailsPath, fullJson.keys(), fullJson.values())

    def getJsonTableMatching(self, name: str = None):
        return {
            SQL.NAME.value: name,
            METRICS.EXACT.value: False, 
            METRICS.ONLY_GOLD.value: False,
            METRICS.ONLY_LLM.value: False,
            METRICS.SCORE.value: 0.0
        }