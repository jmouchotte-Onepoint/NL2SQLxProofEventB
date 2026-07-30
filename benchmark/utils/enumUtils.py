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

class OLLAMA_METRICS(Enum):
    TIMEOUT = 'timeout'
    TOTAL_DURATION = 'total_duration'
    LOAD_DURATION = 'load_duration'
    PROMPT_EVAL_COUNT = 'prompt_eval_count'
    PROMPT_EVAL_DURATION = 'prompt_eval_duration'
    EVAL_COUNT = 'eval_count'
    EVAL_DURATION = 'eval_duration'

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
    SOURCE_NAME = 'sourceName'

