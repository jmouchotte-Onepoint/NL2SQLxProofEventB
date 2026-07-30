package generic.project.app.type.dico;

import generic.project.app.type.enums.SqlTypeEnums;

public record ColumnDef(
        String name,
        SqlTypeEnums type,
        String description,
        Boolean gold,
        Boolean isDisabled
) {}
