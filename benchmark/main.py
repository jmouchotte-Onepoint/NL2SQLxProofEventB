from utils.filesUtils import loadYaml
from helper.analysisHelper import AnalysisHelper
from rag.ragEngine import ragEngine
from rag.ngram.nGramTfIdfMatcher import NGramTfIdfMatcher

engine = ragEngine()
analysis = AnalysisHelper()

engine.updateDico()

# Construction des Ngram
tableNgram = engine.builTableNgram()
tableColumnsNgram = engine.builColonneNgram()

#tableNgram.export("./table_ngram.json")
#NGramTfIdfMatcher.exportAll(tableColumnsNgram, "./columns_ngram.json")

# Récuperation des meilleurs resultats
goldData = loadYaml('./analyse/7_gold_examples_reformuler.yaml')
#goldData = loadYaml('./analyse/dico/100_requetes_sql.yaml')

for data in goldData:
    #if data['questionId'] not in [19, 64, 65, 70]:
        bestTable = engine.selectBestTable(tableNgram, data['questions'])
        bestColumns = engine.selectBestColumns(tableColumnsNgram, bestTable, data['questions'])
        bestJoins = engine.selectBestJoins(bestTable, bestColumns)
        analysis.compareGoldToSql(data, bestTable, bestColumns)

analysis.saveCompareGoldToSQl(tableResults=analysis.tableResults, columnResults=analysis.columnResults)
