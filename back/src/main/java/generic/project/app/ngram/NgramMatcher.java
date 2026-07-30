package generic.project.app.ngram;

import org.springframework.stereotype.Component;
import generic.project.app.ngram.config.NgramIndex;
import generic.project.app.ngram.context.NgramMatch;
import generic.project.app.ngram.context.NgramVector;

import java.util.*;

@Component
public class NgramMatcher {

    public List<NgramMatch> getNgramResults(List<String> tokens, NgramIndex index, double minScore) {
        NgramVector vector = buildVector(tokens, index);
        return cosineSimilarity(vector, index, minScore);
    }

    private NgramVector buildVector(List<String> tokens, NgramIndex index) {
        NgramVector vector = new NgramVector();
        for (String token : tokens) {
            vector.getTf().merge(token, 1.0, Double::sum);
        }
        for (Map.Entry<String, Double> entry : vector.getTf().entrySet()) {
            Integer df = index.ngramDf().get(entry.getKey());
            if (df == null) continue;
            double idf = Math.log((index.nbElements() + 1.0) / (df + 1.0)) + 1.0;
            vector.getTfIdf().put(entry.getKey(), entry.getValue() * idf);
        }
        double norm = Math.sqrt(
                vector.getTfIdf().values().stream().mapToDouble(v -> v * v).sum()
        );
        vector.setNorm(norm);
        return vector;
    }

    private List<NgramMatch> cosineSimilarity(NgramVector vector, NgramIndex index, double minScore) {
        if (vector.getNorm() == 0) return List.of();
        List<NgramMatch> results = new ArrayList<>();
        for (Map.Entry<String, Map<String, Double>> entry : index.tableVectors().entrySet()) {
            String label = entry.getKey();
            double dotProduct = 0.0;
            for (Map.Entry<String, Double> qEntry : vector.getTfIdf().entrySet()) {
                Double tVal = entry.getValue().get(qEntry.getKey());
                if (tVal != null) dotProduct += qEntry.getValue() * tVal;
            }
            if (dotProduct > 0) {
                double norm = index.tableNorms().getOrDefault(label, 1.0);
                double score = dotProduct / (vector.getNorm() * norm);
                if (score > minScore) results.add(new NgramMatch(label, score));
            }
        }
        return results.stream()
                .sorted(Comparator.comparingDouble(NgramMatch::score).reversed())
                .toList();
    }
}

