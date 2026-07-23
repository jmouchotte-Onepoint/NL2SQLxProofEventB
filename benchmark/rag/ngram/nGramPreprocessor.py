from typing import List, Tuple
import re, unicodedata

STOPWORDS_GENERIC = {"un", "une", "des", "le", "la", "les", "en", "dans", "ce", "cet", "si", "ne", "pas", "elle", "il",
                     "ces", "et", "ou", "a", "de", "du", "au", "aux", "pour", "sur", "par", "is", "sinon", "on", "qu",
                     "ont", "est", "sont", "qui", "que", "quoi", "se", "chaque", "son", "sa", "ses", "nos", "vos", "leurs",
                     "leur", "seuls", "seul", "seule", "sous", "comme", "cela", "ca", "ainsi", "alors", "donc", "or", "ni", "car", 
                     "quels", "quelle", "quelles", "dont", "l", "d", "s", "avec", "ayant", "eu", "meme", "sans", "aucune", "aucun", 
                     "plus", "moins", "tres", "peu", "beaucoup", "cette", "cet", "celles", "ceux", "c'est", "s'est", "moyen", "entre", 
                     "ecart", "cours", "fillon", "tranche", "repartition", "liste", "listes", "tombe", "ci", "total", "totaux",
                     "croise", "croises", "derniers", "dernieres", "enregistre", "enregistres", "statut", "statuts", "regroupe",
                     "parmi", "parmis", "dernier", "vs", "turnover", "combien", "pris", "prise", "prises", "restant", 
                     "restants", "recu", "recus", "top", "haut", "bas", "encore", "actif", "actifs", "active", "actives",
                     "longue", "long", "longs", "courte", "court", "courts", "ex", "exemple", "exemples",  'filtre', 'porte',
                     "dire", "plein", "permet", "places", "obtenir", "reliant", "renseignee", "renseignes", "renseigner",
                     "listant", "supplementaire", "supplementaires", "gere", "geres", "gestion", "table", "tables", "montant", "montants",
                     "joignabilite", "identidiant", "identifiant", "identifiants", "entite", "entites", "entree", "entrees", 
                     "reference", "references", "contient", "contenant", "valeur", "valeurs", "apparait",
                     "info", "infos", "donnee", "donnees", "element", "elements", "ligne", "lignes", "colonne", "colonnes", 
                     "champ", "champs", "objet", "objets", "resultat", "resultats", "mot", "select", "reelle", "prenant",
                     "associer", "associé", "avant", "existe", "non", "fois", "plusieurs", "termine", "requete", "associe", "autre"}
 
STOPWORDS_TIMES = {"date","moment", "aujourd'hui", "aujourdhui", "depuis", "fin", "ans", "mois", "annee", "annees", "heures",
                   "heure", "jour", "jours", "janvier", "fevrier", "mars", "avril", "mai", "juin", "juillet", "aout",
                   "septembre", "octobre", "novembre", "decembre", "mensuelle", "annuelle", "trimestre", "debut",
                   "actuellement", "actuel", "actuels"}

STOPWORDS = set(STOPWORDS_GENERIC | STOPWORDS_TIMES)

class NGramPreprocessor:

    def __init__(self):
        pass

    def normalize(text):
        text = unicodedata.normalize('NFD', text)
        text = re.sub(r'[\u0300-\u036f]', '', text)
        text = re.sub(r'\b\d+(\.\d+)?\b', ' ', text)
        text = re.sub(r'\b\d{1,4}[-/]\d{1,2}[-/]\d{1,4}\b', ' ', text)
        # Normalization des mots clefs importants uniquement
        text = re.sub(r'\b(etablissements)\b', 'etablissement', text)
        text = re.sub(r'\b(dossiers)\b', 'dossier', text)
        text = re.sub(r'\b(contrats)\b', 'contrat', text)
        text = re.sub(r'\b(salaries)\b', 'salarie', text)
        text = re.sub(r'\b(entreprises)\b', 'entreprise', text)
        return text.lower()

    def getkeywordsTokenize(question: str):
        # Formattage en minuscules, suppression nombres
        question = NGramPreprocessor.normalize(question)
        # Supprimer les stopwords
        if STOPWORDS:
            stopwordsPattern = r'\b(' + '|'.join(re.escape(w) for w in STOPWORDS) + r')\b'
            question = re.sub(stopwordsPattern, ' ', question)
        # Garder que les mots restants
        return re.findall(r'\b[\w-]+\b', question)

    # Récuperation des mots clefs par question
    def getKeywordsFromNGrams(question: str, ngramSizes: Tuple[int, ...] = (1, 2, 3, 4)):
        ngrams = []
        keywords = NGramPreprocessor.getkeywordsTokenize(question)
        for n in ngramSizes:
            ngrams.extend(NGramPreprocessor.getNgrams(keywords, n))
        return ngrams
    
    def getNgrams(keywords: List[str], n: int):
        return [' '.join(keywords[i:i+n]) for i in range(len(keywords)-n+1)]