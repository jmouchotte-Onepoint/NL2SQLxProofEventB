package generic.project.app.utils;

import lombok.experimental.UtilityClass;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
public class SqlUtils {

    private static final Pattern ILIKE_LOWER = Pattern.compile(
            "(?<!lower\\()\\b([a-zA-Z_][\\w.]*)\\s+ILIKE\\s+lower\\(",
            Pattern.CASE_INSENSITIVE
    );

    public static String updateLowerConditions(String sql) {
        Matcher matcher = ILIKE_LOWER.matcher(sql);
        return matcher.replaceAll("lower($1) LIKE lower(");
    }

    public static String removeLastSemicolon(String sql) {
        String trimmed = sql.trim();
        while (trimmed.endsWith(";")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
        }
        return trimmed;
    }

    public static String replaceIlikeToLike(String sql){
        return sql.replaceAll("(?i)\\bILIKE\\b", "LIKE");
    }
}
