package generic.project.app.calcite;

import lombok.AllArgsConstructor;
import org.apache.calcite.rel.type.RelDataType;
import org.apache.calcite.rel.type.RelDataTypeFactory;
import org.apache.calcite.schema.SchemaPlus;
import org.apache.calcite.schema.Table;
import org.apache.calcite.schema.impl.AbstractSchema;
import org.apache.calcite.schema.impl.AbstractTable;
import org.apache.calcite.tools.Frameworks;
import generic.project.app.type.dico.TableDef;
import generic.project.app.type.enums.SqlTypeEnums;

import java.util.HashMap;
import java.util.Map;

@AllArgsConstructor
public class CalciteSchemaBuilder {

    public static SchemaPlus buildSchemaFromDico(Map<String, TableDef> dico) {
        SchemaPlus root = Frameworks.createRootSchema(true);
        Map<String, SchemaPlus> schemaCache = new HashMap<>();

        for (TableDef def : dico.values()) {
            String schemaName = def.schema().toLowerCase();
            if (!Boolean.TRUE.equals(def.isDisabled())){
                String tableName = def.table().toLowerCase();
                SchemaPlus schema = schemaCache.computeIfAbsent(
                        schemaName,
                        s -> root.add(s, new AbstractSchema())
                );
                schema.add(tableName, toCalciteTable(def));
            }
        }
        return root;
    }

    private static Table toCalciteTable(TableDef def) {
        return new AbstractTable() {
            @Override
            public RelDataType getRowType(RelDataTypeFactory typeFactory) {
                RelDataTypeFactory.Builder builder = typeFactory.builder();
                def.columns().forEach((name, col) -> {
                    if (!Boolean.TRUE.equals(col.isDisabled())){
                        builder.add(name, SqlTypeEnums.resolve(col.type().toString()));
                    }
                });
                return builder.build();
            }
        };
    }

}
