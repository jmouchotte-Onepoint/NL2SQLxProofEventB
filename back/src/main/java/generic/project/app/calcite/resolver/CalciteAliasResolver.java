package generic.project.app.calcite.resolver;

import org.apache.calcite.sql.SqlCall;
import org.apache.calcite.sql.SqlIdentifier;
import org.apache.calcite.sql.SqlKind;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.util.SqlShuttle;
import generic.project.app.exceptions.ExceptionMessage;
import generic.project.app.exceptions.validation.ValidationStructureException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CalciteAliasResolver extends SqlShuttle {

    public final Map<String, String> mapSchemaTableAlias = new HashMap<>();

    @Override
    public SqlNode visit(SqlCall call) {
        if (call.getKind() == SqlKind.AS) {

            SqlNode left = call.operand(0);
            String alias = call.operand(1).toString();

            if (left instanceof SqlIdentifier id) {
                if (id.names.size() == 2) {
                    mapSchemaTableAlias.put(id.names.get(0) + "." + id.names.get(1), alias);
                } else {
                    mapSchemaTableAlias.put(id.names.getFirst(), alias);
                }
            }
        }
        return super.visit(call);
    }

    public String getSchemaTableAlias(String schemaTableName){
        String alias = mapSchemaTableAlias.get(schemaTableName.toUpperCase());
        if (Objects.isNull(alias)){
            throw new ValidationStructureException(ExceptionMessage.CONDITIONS_BAD_FORMAT.getMessage(schemaTableName));
        }
        return alias;
    }
}