package generic.project.app.type.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import org.apache.calcite.sql.type.SqlTypeName;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum SqlTypeEnums {

    STRING   ("string",     SqlTypeName.VARCHAR),
    CHAR     ("char",       SqlTypeName.CHAR),
    VARCHAR  ("varchar",    SqlTypeName.VARCHAR),
    CHARACTER("character",  SqlTypeName.VARCHAR),
    TEXT     ("text",       SqlTypeName.VARCHAR),
    INT      ("int",        SqlTypeName.INTEGER),
    LONG     ("long",       SqlTypeName.BIGINT),
    BIGINT   ("bigint",     SqlTypeName.BIGINT),
    NUMERIC  ("numeric",    SqlTypeName.DECIMAL),
    BOOLEAN  ("boolean",    SqlTypeName.BOOLEAN),
    DATE     ("date",       SqlTypeName.DATE),
    TIMESTAMP("timestamp",  SqlTypeName.TIMESTAMP),
    ARRAY    ("array",      SqlTypeName.ARRAY),
    UUID     ("uuid",       SqlTypeName.VARCHAR);

    private final String stringTypeName;
    private final SqlTypeName sqlTypeName;

    private static final Map<String, SqlTypeEnums> KEY = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(e -> e.stringTypeName, Function.identity()));

    SqlTypeEnums(String stringTypeName, SqlTypeName sqlTypeName) {
        this.stringTypeName = stringTypeName;
        this.sqlTypeName = sqlTypeName;
    }

    public SqlTypeName toSqlTypeName() {
        return sqlTypeName;
    }

    public static SqlTypeName resolve(String stringTypeName) {
        SqlTypeEnums entry = KEY.get(stringTypeName);
        return entry != null ? entry.sqlTypeName : SqlTypeName.ANY;
    }

    @JsonCreator
    public static SqlTypeEnums fromValue(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Type cannot be null");
        }
        String normalized = value.toLowerCase().trim().split(" ")[0];
        return Arrays.stream(values())
                .filter(e -> e.stringTypeName.equalsIgnoreCase(normalized))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Unknown type: " + value + " (normalized: " + normalized + ")"));
    }
}
