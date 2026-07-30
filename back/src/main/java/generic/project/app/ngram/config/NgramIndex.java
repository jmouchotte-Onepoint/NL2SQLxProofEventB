package generic.project.app.ngram.config;

import java.util.Map;

public record NgramIndex(
        int nbElements,
        Map<String, Integer> ngramDf,
        Map<String, Map<String, Double>> tableVectors,
        Map<String, Double> tableNorms
) {}
