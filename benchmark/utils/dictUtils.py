from collections import defaultdict

def mergeDefaultdicts(d1, d2):
    merged = defaultdict(d1.default_factory)
    for k, v in d1.items():
        if isinstance(v, defaultdict):
            merged[k] = mergeDefaultdicts(v, d2[k]) if k in d2 else v
        elif isinstance(v, set):
            merged[k] = v | d2.get(k, set())
        else:
            merged[k] = v
    for k, v in d2.items():
        if k not in d1:
            merged[k] = v
        elif isinstance(v, defaultdict):
            pass  # déjà traité
        elif isinstance(v, set):
            pass  # déjà traité
        else:
            merged[k] += v
    return merged