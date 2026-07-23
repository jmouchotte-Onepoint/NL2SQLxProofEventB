from collections import defaultdict
from typing import Dict, List, Tuple
from rag.ngram.nGramPreprocessor import NGramPreprocessor
import math

class NGramTfIdfMatcher():

    def __init__(self): 
        self.NbTables = 26
        self.ngramDf: Dict[str, int] = defaultdict(int)
        self.tableVectors: Dict[str, Dict[str, float]] = {}
        self.tableNorms: Dict[str, float] = {}

    # Construction du NGramm
    def build(self, tableNgramTf: Dict[str, Dict[str, float]], dfTracker: Dict[str, set]):
        self.NbTables = len(tableNgramTf)
        # Calcule Fréquence d'apaprition de chaque mot pour toute les tables
        for token, tables_set in dfTracker.items():
            self.ngramDf[token] = len(tables_set)
        # Calcule TF-IDF et norme L2 pour chaque table
        for keyword, tfDict in tableNgramTf.items():
            tfidf: Dict[str, float] = {}
            for token, tf in tfDict.items():
                df = self.ngramDf.get(token, 1)
                idf = math.log((self.NbTables + 1) / (df + 1)) + 1  # IDF lissé
                tfidf[token] = tf * idf
            # Norme L2
            norm = math.sqrt(sum(v * v for v in tfidf.values()))
            self.tableVectors[keyword] = tfidf
            self.tableNorms[keyword] = norm if norm > 0 else 1.0
        self.isbuilt = True
        #print(f"[build] Index TF-IDF construit — {sum(len(v) for v in self.tableVectors.values())} entrées N-gram au total")
        return self
    
    def initQuestion(self, question: str, ngramSizes: Tuple[int, ...] = (1, 2, 3, 4), debug: bool=False):    
        if not self.isbuilt:
            raise RuntimeError("Appelez build() avant score()")
        
        questionNgrams = NGramPreprocessor.getKeywordsFromNGrams(question, ngramSizes)
        if not questionNgrams:
            return []
        
        # Vecteur TF de la requête
        self.questionTf: Dict[str, float] = defaultdict(float)
        for token in questionNgrams:
            self.questionTf[token] += 1

        # TF-IDF requête
        self.questionTfIdf: Dict[str, float] = {}
        for token, tf in self.questionTf.items():
            df = self.ngramDf.get(token)
            if df is None or df == 0:
                if debug: 
                    print("KO", len(self.ngramDf))            
                continue
            idf = math.log((self.NbTables + 1) / (df + 1)) + 1
            self.questionTfIdf[token] = tf * idf

        self.questionNorm = math.sqrt(sum(v * v for v in self.questionTfIdf.values()))
        if self.questionNorm == 0:
            return []

    # Retrouve les meilleurs match selons un table de keyword
    def cosinusSimilarity(self, kBest: int=6, minScore: float=0.10, blackList: list=[], debug: bool=False):
        scores: Dict[str, float] = {}
        for keyword, vec in self.tableVectors.items():
            # Eviter de traiter des résultats déjà vu pour maximiser les kBest restant
            if keyword in blackList: 
                continue
            dot_product = 0.0
            for ng in self.questionTfIdf:
                q_value = self.questionTfIdf.get(ng, 0.0)
                t_value = vec.get(ng, 0.0)
                dot_product += q_value * t_value
            cosine = dot_product
            if debug:
                print(f"[cosine] table={keyword} dot_product={dot_product:.6f} question_norm={self.questionNorm:.6f} table_norm={self.tableNorms[keyword]:.6f}")
            if cosine > 0:
                scores[keyword] = cosine / (self.questionNorm * self.tableNorms[keyword])
        ranked = sorted(scores.items(), key=lambda x: x[1], reverse=True)
        return [(keyword, score) for keyword, score in ranked[:kBest] if score > minScore]
        
    # Affichage d'un NGram parmis la liste crée
    def topNgramsForTable(self, key: str, top_n: int = 20) -> List[Tuple[str, float]]:
        vec = self.tableVectors.get(key, {})
        return sorted(vec.items(), key=lambda x: x[1], reverse=True)[:top_n]