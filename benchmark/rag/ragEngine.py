from rag.builders.tableBuilder import TableBuilder
from rag.builders.columnBuilder import ColumnBuilder
from rag.ngram.nGramTfIdfMatcher import NGramTfIdfMatcher
from helper.dicoHelper import DicoHelper
from utils.filesUtils import loadYaml
from utils.dictUtils import mergeDefaultdicts
from utils.enumUtils import SQL
from typing import Dict

class ragEngine():

    def __init__(self, pathToDico: str = "./analyse/dico"):
        self.pathToDico = pathToDico
        self.dataDico = loadYaml(f"{pathToDico}/buildDico.yaml")
        self.dataExample = loadYaml(f"{pathToDico}/100_requetes_sql.yaml")
        pass

    # Génération d'un nouveau dictionnaire avec les bonnes définitions & co
    def updateDico(self, pathToDico: str=None):
        if pathToDico is not None: self.pathToDico = pathToDico
        DicoHelper(self.pathToDico).build()
        self.dataDico = loadYaml(f"{self.pathToDico}/buildDico.yaml")

    def builTableNgram(self):
        tableExampleNgramTf, tableExampleDfTracker = TableBuilder.buildWithSqlExample(self.dataExample)
        tableDicoNgramTf, tableDicoDfTracker = TableBuilder.buildWithDicoEntry(self.dataDico)
        # Somme les deux pour faire un seul Ngram
        tableNgramTf = mergeDefaultdicts(tableExampleNgramTf, tableDicoNgramTf)
        tableDfTracker = mergeDefaultdicts(tableExampleDfTracker, tableDicoDfTracker)
        # Construction du NGram
        return NGramTfIdfMatcher().build(tableNgramTf, tableDfTracker)

    def builColonneNgram(self):
        columnsExampleNgramTf, columnsExampleDfTracker = ColumnBuilder.buildWithSqlExample(self.dataExample)
        columnsDicoNgramTf, columnsDicoDfTracker = ColumnBuilder.buildWithDicoEntry(self.dataDico)
        # Somme les deux pour faire un seul Ngram
        columnsNgramTf = mergeDefaultdicts(columnsExampleNgramTf, columnsDicoNgramTf)
        columnsDfTracker = mergeDefaultdicts(columnsExampleDfTracker, columnsDicoDfTracker)
        # Création d'un nGram / tables pour chaque colonnes
        tableColumnsNgram = {}
        for schemaTableName in columnsNgramTf:
            tableColumnsNgram[schemaTableName] = NGramTfIdfMatcher().build(columnsNgramTf[schemaTableName], columnsDfTracker[schemaTableName])
        return tableColumnsNgram

    # Récupération uniquement grâce à la distance TF-IDF & NGram
    def selectBestTable(self, schemaTableNgram: NGramTfIdfMatcher, question: str):
        #return schemaTableNgram.getKBestTableQuestion(question)
        schemaTableNgram.initQuestion(question)
        return schemaTableNgram.cosinusSimilarity()
    
    # Récupération des meilleurs tables grâce à TF-IDF & 2 règles
    def selectBestColumns(self, schemaTableColumnsNgram: Dict[str, NGramTfIdfMatcher], bestTable: list, question: str):
        bestColumns = []
        blackList = []

        for schemaTableName, score in bestTable:
            schemaTableColumnsNgram[schemaTableName].initQuestion(question, (1, 2))
            
            schemaName, tableName = schemaTableName.split(".")
            tableData = self.dataDico[schemaName][tableName]

            # Récupération des joins
            listSchemaTableNames = [schemaTableName for schemaTableName, score in bestTable]
            for join in tableData.get(SQL.JOINS.value,[]):
                source = join[SQL.SOURCE.value]
                schemaTableSource = f"{source[SQL.SCHEMA.value]}.{source[SQL.TABLE.value]}"
                if schemaTableSource in listSchemaTableNames:
                    bestColumns += [(f"{schemaTableName}.{join[SQL.COLONNES.value]}", 1.0)]
                    bestColumns += [(f"{schemaTableSource}.{source[SQL.COLONNES.value]}", 1.0)]
                    blackList += [join[SQL.COLONNES.value], source[SQL.COLONNES.value]]

            # Ajout des Goldens Columns
            for column in tableData[SQL.COLONNES.value]:
                if column.get(SQL.GOLD.value, False):
                    bestColumns += [(f"{schemaTableName}.{column[SQL.NAME.value]}", 1.0)]
                    blackList += [f"{schemaTableName}.{column[SQL.NAME.value]}"]

            # Meilleurs colonnes selon TfIdf
            if tableData.get(SQL.GOLD.value, False) is True:
                tableBestColumns = schemaTableColumnsNgram[schemaTableName].cosinusSimilarity(5, 0.20, blackList)
            else:
                tableBestColumns = schemaTableColumnsNgram[schemaTableName].cosinusSimilarity(4, 0.25, blackList)

            # Formattage du resultat
            for bColumn, bScore in tableBestColumns:
                bestColumns += [(f"{schemaTableName}.{bColumn}",bScore)]

        #suppression des doublons
        return list(dict(bestColumns).items())