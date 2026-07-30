package generic.project.app.utils;

import lombok.experimental.UtilityClass;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@UtilityClass
public class TextUtils {

    public static List<String> tokenize(String input) {
        return Arrays.stream(input.split("\\s+"))
                .filter(w -> !w.isBlank())
                .toList();
    }

    public static String normalize(String input) {
        if (input == null) return "";
        String text = Normalizer.normalize(input, Normalizer.Form.NFD);
        text = text.toLowerCase();
        text = text.replaceAll("\\p{M}", "");
        return text.replaceAll("[^a-z0-9]", " ");
    }

    public static String singularize(String w) {
        int len = w.length();
        if (len > 3 && w.charAt(len - 1) == 's' && w.charAt(len - 2) != 's') {
            return w.substring(0, len - 1);
        }
        return w;
    }

    public static List<String> filter(List<String> tokens, Set<String> stopwords) {
        List<String> result = new ArrayList<>();
        for (String w : tokens) {
            if (!stopwords.contains(w)) {
                result.add(w);
            }
        }
        return result;
    }

}
