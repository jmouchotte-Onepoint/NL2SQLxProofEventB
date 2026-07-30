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
            #tableColumnsNgram[schemaTableName] = NGramTfIdfMatcher().build(columnsNgramTf[schemaTableName], columnsDfTracker[schemaTableName], schemaTableName + ".")
        return tableColumnsNgram

    # Récupération uniquement grâce à la distance TF-IDF & NGram
    def selectBestTable(self, schemaTableNgram: NGramTfIdfMatcher, question: str):
        #return schemaTableNgram.getKBestTableQuestion(question)
        schemaTableNgram.initQuestion(question)
        return schemaTableNgram.cosinusSimilarity(6, 0.12)
    
    # Récupération des meilleurs tables grâce à TF-IDF & 2 règles
    def selectBestColumns(self, schemaTableColumnsNgram: Dict[str, NGramTfIdfMatcher], bestTable: list, question: str):

        listSchemaTableNames = [schemaTableName for schemaTableName, score in bestTable]
        bestColumns = []
        blackList = []
        
        for schemaTableName, score in bestTable:

            tableBestColumns = []
            schemaTableColumnsNgram[schemaTableName].initQuestion(question, (1, 2))
            tableData = self.dataDico[schemaTableName]

            # Ajout des Goldens Columns
            for columnName, columnData in tableData[SQL.COLONNES.value].items():
                if columnData.get(SQL.GOLD.value, False): #TODO LIMIT GOLD ?
                    tableBestColumns += [(f"{columnData[SQL.NAME.value].split(".")[-1]}", 1.0)]
                    bestColumns += [(f"{columnData[SQL.NAME.value]}", 1.0)]
                    blackList += [f"{columnData[SQL.NAME.value]}"]
            
            # Ajout des tables selon les joins
            tableBestColumns += schemaTableColumnsNgram[schemaTableName].cosinusSimilarity(5, 0.20)
            for columnName, columnScore in tableBestColumns:
                if columnScore > 0.25:
                    join = tableData.get(SQL.JOINS.value).get(columnName, None)
                    if join is not None and join.get(SQL.SOURCE.value) in listSchemaTableNames:
                        bestColumns += [(f"{join.get(SQL.SOURCE_NAME.value)}", 1.0)]
                        bestColumns += [(f"{join.get(SQL.NAME.value)}", 1.0)]
                        blackList += [columnName, join.get(SQL.SOURCE_NAME.value).split(".")[-1]]
                        continue
                                    
            # Meilleurs colonnes selon TfIdf
            if tableData.get(SQL.GOLD.value, False) is True:
                tableBestColumns = schemaTableColumnsNgram[schemaTableName].cosinusSimilarity(5, 0.20, blackList)
            else:
                tableBestColumns = schemaTableColumnsNgram[schemaTableName].cosinusSimilarity(4, 0.25, blackList)
            # Formattage du resultat
            for bColumn, bScore in tableBestColumns:
                bestColumns += [(f"{schemaTableName}.{bColumn}",bScore)]
 
            # Récupération des joins TODO
            # listSchemaTableNames = [schemaTableName for schemaTableName, score in bestTable]
            # for join in tableData.get(SQL.JOINS.value,[]):
            #     source = join[SQL.SOURCE.value]
            #     schemaTableSource = f"{source[SQL.SCHEMA.value]}.{source[SQL.TABLE.value]}"
            #     if schemaTableSource in listSchemaTableNames and join[SQL.COLONNES.value] == source[SQL.COLONNES.value]:
            #         bestColumns += [(f"{schemaTableName}.{join[SQL.COLONNES.value]}", score)]
            #         bestColumns += [(f"{schemaTableSource}.{source[SQL.COLONNES.value]}", score)]
            #         blackList += [join[SQL.COLONNES.value], source[SQL.COLONNES.value]]
            #         print((f"{schemaTableName}.{join[SQL.COLONNES.value]}", score), (f"{schemaTableSource}.{source[SQL.COLONNES.value]}", score))


        #suppression des doublons
        return list(dict(bestColumns).items())
    

    def selectBestJoins(self, bestTable: Dict, bestColumnDict: Dict):
        sqlJoin = []
        blacklist = []
        listBestColumns = [column for column, score in bestColumnDict]        
        for column, score in bestColumnDict :
            schemaName, tableName, columnName = column.split(".")
            tableData = self.dataDico[f"{schemaName}.{tableName}"]
            join = tableData.get(SQL.JOINS.value, {}).get(columnName, None)
            if join is not None :
                joinOrigine = join.get(SQL.NAME.value)
                joinSource = join.get(SQL.SOURCE_NAME.value)
                bestJoin = [min(joinOrigine, joinSource),max(joinOrigine, joinSource)]
                if bestJoin not in blacklist and joinSource in listBestColumns:
                    sqlJoin.append(bestJoin)
                    blacklist.append(bestJoin)
                        
        return sqlJoin
    

    # Colonne Score > 0.25 ajouter Source + Origine Join
    # Colonne Score > 0.35 ajouter le JOIN dans BestJoin
    