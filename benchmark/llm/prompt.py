def formatSchemaForLLM(minimalBuildDico: dict) -> str:
    """
    Formate le schéma de manière simple et compacte pour le LLM.
    """
    lines = []
    
    for schema_name in sorted(minimalBuildDico.keys()):
        schema_tables = minimalBuildDico[schema_name]
        
        for table_name in sorted(schema_tables.keys()):
            table_info = schema_tables[table_name]
            full_table_name = f"{schema_name}.{table_name}"
            
            lines.append(f"TABLE {full_table_name}")
            
            # Colonnes
            if table_info.get("columns"):
                for col in table_info["columns"]:
                    col_name = col.get("name", "")
                    col_type = col.get("type", "")
                    col_description = col.get("description", "")

                    if col_type:
                        lines.append(f"  {col_name} ({col_type}) - {col_description}")
                    else:
                        lines.append(f"  {col_name} - {col_description}")
            
            # Joins
            if table_info.get("joins"):
                for join in table_info["joins"]:
                    source = join.get("source", {})
                    source_schema = source.get("schema", "")
                    source_table = source.get("table", "")
                    source_col = source.get("columns", "")
                    if source_table:
                        lines.append(f"  -> JOIN: {source_schema}.{source_table}.{source_col}")
            
            lines.append("")  # Ligne vide entre tables
    
    return "\n".join(lines)


def getSystemPrompt(buildDico: dict, bestColumnsList: list, bestJoinsList: list = None) -> str:

    schemas = buildSchemaPrompt(buildDico, bestColumnsList, bestJoinsList)
 
    formatted_schema = formatSchemaForLLM(schemas) if isinstance(schemas, dict) else str(schemas)    
    template = """
    You are an expert SQL assistant. Your only task is to convert a natural language question into a single, valid SQL query.

    SCHEMA:
    {SCHEMAS}

    RULES:
    1. Output ONLY the SQL query — no explanation, no markdown, no comments.
    2. Use ONLY the tables and columns listed in the schema below. Never hallucinate column or table names.
    3. Always prefer JOINs over subqueries when both are possible.
    4. Use table aliases to keep queries readable (e.g., "fc" for fact_contrat).
    5. If the question is ambiguous, choose the most common interpretation.
    6. For aggregations, always add a GROUP BY on all non-aggregated SELECT columns. 
    7. MANDATORY — For ILIKE text comparisons ALWAYS wrap both sides with lower() write: lower(alias.column) ILIKE lower('%value%').    
    8. If the question cannot be answered with the given schema, reply exactly: UNSUPPORTED_QUERY
    9. If exists add "_deleted IS NULL" as filter for active records.
    10. Always use SELECT DISTINCT to avoid duplicate rows, unless the query is an aggregation (COUNT, SUM, AVG, etc.).
    11. Never use SELECT * — always name the columns explicitly.

    """
    
    return template.format(
        SCHEMAS=formatted_schema
    )


def ensureTableEntry(schemaName: str, tableName: str, buildDico: dict, minimalBuildDico: dict):
    table_source = buildDico.get(schemaName + "." + tableName, {})
    if table_source is None:
        return None, None
    

    if schemaName not in minimalBuildDico:
        minimalBuildDico[schemaName] = {}

    if tableName not in minimalBuildDico[schemaName]:
        minimalBuildDico[schemaName][tableName] = {
            "table": table_source.get("table", tableName),
            "schema": table_source.get("schema", schemaName),
            "description": table_source.get("description", ""),
            "columns": [],
            "joins": [],
        }

    return table_source, minimalBuildDico[schemaName][tableName]

def buildSchemaPrompt(buildDico: dict, bestColumnsList: list, bestJoinsList: list = None) -> str:
    minimalSchemaDico = {}
    processed_tables = set()

    # Étape 1: Construire l'entrée minimale pour chaque colonne
    for column in bestColumnsList:
        parts = column.split('.')
        if len(parts) != 3:
            continue
        
        schemaName, tableName, columnName = parts
        tableSource, tableEntry = ensureTableEntry(schemaName, tableName, buildDico, minimalSchemaDico)
        if tableSource is None:
            continue

        processed_tables.add((schemaName, tableName))

        source_columns = tableSource.get("columns", [])
        for columnName, columnInfo in source_columns.items():
            columnInfo["name"] = columnName
            if columnInfo not in tableEntry["columns"]:
                tableEntry["columns"].append(columnInfo)
                break
  
    # Étape 2: Construire les joins principaux
    for join in bestJoinsList or []:

        leftJoin = join[0].split('.')
        rightJoin = join[1].split('.')
        if len(leftJoin) != 3 or len(rightJoin) != 3:
            continue

        leftJoinSchemaName, leftJoinTableName, leftJoinColumnName = leftJoin
        rightJoinSchemaName, rightJoinTableName, rightJoinColumnName = rightJoin

        if leftJoinSchemaName not in minimalSchemaDico or leftJoinTableName not in minimalSchemaDico.get(leftJoinSchemaName, {}):
            continue

        minimalSchemaDico[leftJoinSchemaName][leftJoinTableName]["joins"].append({
            "columns": leftJoinColumnName,
            "source": {
                "table": rightJoinTableName,
                "schema": rightJoinSchemaName,
                "columns": rightJoinColumnName
            }
        })   

    return minimalSchemaDico