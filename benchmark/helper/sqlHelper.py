import re
class SqlHelper:

    def __init__(self, sql: str):
        self.sqlMapTableAlias = self.getMapTableAlias(sql)
        self.sqlCleaned  = self.getCleanAndNormalizeSql(sql, self.sqlMapTableAlias)

    # Récupération des Alias pour remplacer et lister les tables
    def getMapTableAlias(self, sql:str):
        alias_map = {}
        pattern = r"(?:FROM|JOIN)\s+([\w.]+)(?:\s+AS\s+(\w+)|\s+(\w+))?"
        for full_name, alias_as, alias_bare in re.findall(pattern, sql, re.I):
            table = full_name.lower()
            alias = (alias_as or alias_bare or None)
            if alias:
                alias_map[alias.lower()] = table  
        return alias_map
    
    # Supprime le bruit de la requête et les alias
    def getCleanAndNormalizeSql(self, sql: str, sqlMapTableAlias: dict):
        sql = re.sub(r"\s+|;", " ", sql).strip()
        sql = re.sub(r"\s+AS\s+\w+", "", sql, flags=re.I)
        for alias in sqlMapTableAlias:
            table = sqlMapTableAlias[alias]
            # Remplace uniquement les mots complets
            pattern = r'\b{}\b'.format(re.escape(alias))
            sql = re.sub(pattern, table, sql)
        return re.sub(r"\s+", " ", sql).strip().lower()

    def getListTable(self):
        return sorted({v for k, v in self.sqlMapTableAlias.items() if k == v or "." in v})
    
   # Formatter une expression en columns sans Koala et trié
    def getListColumns(self):
        columns = re.findall(r"\b\w+\.\w+\.\w+\b", self.sqlCleaned)
        return columns

    # Récupération de tous les JOINS
    def getListJoins(self):
        sqlJoin = []
        for allJoinConditions in re.findall(r"\bON\b\s*(.+?)(?=\b(?:WHERE|JOIN|GROUP|ORDER|HAVING|LIMIT|LEFT|RIGHT|FULL|CROSS|INNER|UNION)\b|$)", self.sqlCleaned, re.I):
            colonneA, colonneB = allJoinConditions.replace(" ","").split("=")
            sqlJoin.append([min(colonneA, colonneB),max(colonneA, colonneB)])
        return sqlJoin