import utils.filesUtils as files
from utils.enumUtils import SQL
import os

COLUMNS_BLACK_LIST = ["cree_le", "cree_par", "modifie_par", "supprime_le", "supprime_par",
                      "_dlt_load_id", "_dlt_id", "_last_update", "_valid_from", "_valid_to"]

class DicoHelper():

    def __init__(self, pathToDico: str):
        self.listPath = []
        self.pathToDico = pathToDico
        self.listPathYamlTable(f"{pathToDico}/schema")
        self.definition = files.loadYaml(f"{pathToDico}/definition.yaml")
        pass

    # Récupération de tous les fichiers pour chaque table
    def listPathYamlTable(self, path):
        for root, dirs, files in os.walk(path):
            for file in files:
                self.listPath.append(os.path.join(root, file))

    def build(self):
        dicoDatabase = {}
        for path in self.listPath:
            data = files.loadYaml(path)
            # Initilisation du schema
            if SQL.SCHEMA.value in data:
                schema = data[SQL.SCHEMA.value]

            columnsJsonData = {}
            columns = data[SQL.COLONNES.value]
            for col in columns:
                colName = col[SQL.NAME.value]
                col[SQL.NAME.value] = f"{schema}.{data[SQL.TABLE.value]}.{colName}"
                # Conserver que les tables utiles
                if colName not in COLUMNS_BLACK_LIST:
                    try: 
                        # Ajout et conservation uniquement si description
                        col = col | {SQL.DESCRIPTION.value: self.definition[colName]}
                        columnsJsonData[colName] = col
                    except:
                        continue
            
            # Update le schema
            data[SQL.COLONNES.value] = columnsJsonData

            joinsJsonData = {}
            joins = data.get(SQL.JOINS.value, [])
            for join in joins:
                joinName = join[SQL.COLONNES.value]
                # Conserver que les joins utiles
                if joinName not in COLUMNS_BLACK_LIST:
                    try:
                        # Ajout et conservation uniquement si description
                        source = join[SQL.SOURCE.value]
                        sourceName = source[SQL.SCHEMA.value] + "." + source[SQL.TABLE.value] + "." + source[SQL.COLONNES.value]
                        joinColumnName = f"{schema}.{data[SQL.TABLE.value]}.{joinName}"
                        joinsJsonData[joinName] = {
                            SQL.NAME.value: joinColumnName, 
                            SQL.SOURCE.value: source[SQL.SCHEMA.value] + "." + source[SQL.TABLE.value],
                            SQL.SOURCE_NAME.value: sourceName,
                        }
                    except:
                        continue
            data[SQL.JOINS.value] = joinsJsonData

            tableName = data.get(SQL.TABLE.value)
            keyValue = f"{schema}.{tableName}"
            if keyValue not in dicoDatabase:
                dicoDatabase[keyValue] = data

        # Sauvegarde du dictionnaire complet
        files.writeYamlFile(f"{self.pathToDico}/buildDico.yaml", dicoDatabase)