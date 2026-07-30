package generic.project.app.type.dico;

import java.util.Map;

public record TableDef(
        String table,
        String schema,
        String description,
        Boolean gold,
        Boolean isDisabled,
        Map<String, ColumnDef> columns,
        Map<String, JoinDef> joins
) {}
