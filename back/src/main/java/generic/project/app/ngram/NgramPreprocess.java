package generic.project.app.ngram;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import generic.project.app.utils.TextUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
@AllArgsConstructor
public class NgramPreprocess {

    private final Set<String> stopwords;

    public List<String> tokenizeInput(String input) {
        String normalized = TextUtils.normalize(input);
        List<String> tokens = TextUtils.tokenize(normalized);
        List<String> stemmed = tokens.stream()
                .map(TextUtils::singularize)
                .toList();
        return TextUtils.filter(stemmed, stopwords);
    }

    public List<String> buildTokenNgramList(List<String> tokens, int min, int max) {
        List<String> result = new ArrayList<>();
        for (int size = min; size <= max; size++) {
            for (int i = 0; i <= tokens.size() - size; i++) {
                result.add(String.join(" ", tokens.subList(i, i + size)));
            }
        }
        return result;
    }
}
