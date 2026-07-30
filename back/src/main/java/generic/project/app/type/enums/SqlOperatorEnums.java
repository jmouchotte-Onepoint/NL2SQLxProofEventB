package generic.project.app.type.enums;

import org.apache.calcite.sql.SqlOperator;
import org.apache.calcite.sql.fun.SqlStdOperatorTable;

public enum SqlOperatorEnums {

    EQUALS              (SqlStdOperatorTable.EQUALS),
    NOT_EQUALS          (SqlStdOperatorTable.NOT_EQUALS),
    GREATER_THAN        (SqlStdOperatorTable.GREATER_THAN),
    GREATER_THAN_OR_EQUAL(SqlStdOperatorTable.GREATER_THAN_OR_EQUAL),
    LESS_THAN           (SqlStdOperatorTable.LESS_THAN),
    LESS_THAN_OR_EQUAL  (SqlStdOperatorTable.LESS_THAN_OR_EQUAL),
    LIKE                (SqlStdOperatorTable.LIKE);

    private final SqlOperator sqlOperator;

    SqlOperatorEnums(SqlOperator sqlOperator) {
        this.sqlOperator = sqlOperator;
    }

    public SqlOperator toSqlOperator() {
        return sqlOperator;
    }
}
