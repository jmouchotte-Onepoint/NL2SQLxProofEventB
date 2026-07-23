from enum import Enum

class OLLAMA(Enum):
    QUESTIONS = 'questions'
    QUESTION_ID = 'questionId'

class METRICS(Enum):
    NAME = 'metrics'
    TOTAL = 'total'
    EXCPECTED = 'expected'
    SCORE = 'score'
    EXACT = 'exact'
    ONLY_GOLD = 'onlyGold'
    ONLY_LLM = 'onlyLlm'

class SQL(Enum):
    SQL_KEY = 'sql'
    NAME = 'name'
    GOLD = 'gold'
    TYPE = 'type'
    SCHEMA = 'schema'
    TABLE = 'table'
    DESCRIPTION = 'description'
    JOINS = 'joins'
    COLONNES = 'columns'
    SOURCE = 'source'

