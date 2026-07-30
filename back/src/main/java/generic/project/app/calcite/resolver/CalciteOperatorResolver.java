package generic.project.app.calcite.resolver;

import org.apache.calcite.sql.SqlCall;
import org.apache.calcite.sql.SqlKind;
import org.apache.calcite.sql.fun.SqlStdOperatorTable;
import org.apache.calcite.sql.util.SqlBasicVisitor;
import generic.project.app.exceptions.ExceptionMessage;
import generic.project.app.exceptions.validation.ValidationForbiddenException;

import java.util.Set;

public class CalciteOperatorResolver extends SqlBasicVisitor<Void> {

    private static final Set<String> ALLOWED_FUNCTIONS = Set.of(
            SqlStdOperatorTable.LOWER.toString(),
            SqlStdOperatorTable.COALESCE.toString(),
            SqlStdOperatorTable.COUNT.toString()
    );

    @Override
    public Void visit(SqlCall call) {
        SqlKind kind = call.getKind();
        return switch (kind) {
            case SELECT, ORDER_BY, DESCENDING, AS, JOIN, LIKE, EXTRACT, EQUALS, AND, OR, IS_NULL, IS_TRUE, IS_FALSE,
                 IS_NOT_NULL -> super.visit(call);
            case OTHER_FUNCTION -> {
                if (ALLOWED_FUNCTIONS.contains(call.getOperator().toString())) {
                    yield super.visit(call);
                }
                throw new SecurityException(ExceptionMessage.OPERATION_FORBIDDEN.getMessage(call.getOperator()));
            }
            default -> throw new SecurityException(ExceptionMessage.OPERATION_FORBIDDEN.getMessage(kind));
        };
    }
}
