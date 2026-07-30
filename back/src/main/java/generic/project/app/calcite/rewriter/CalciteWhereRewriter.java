package generic.project.app.calcite.rewriter;

import lombok.AllArgsConstructor;
import org.apache.calcite.sql.*;
import org.apache.calcite.sql.fun.SqlStdOperatorTable;
import org.apache.calcite.sql.parser.SqlParserPos;
import org.apache.calcite.util.TimestampString;
import org.springframework.stereotype.Component;
import generic.project.app.calcite.resolver.CalciteAliasResolver;
import generic.project.app.exceptions.ExceptionMessage;
import generic.project.app.controller.dto.UserConditionsDto;
import generic.project.app.type.dico.TableDef;
import generic.project.app.type.enums.SqlOperatorEnums;
import generic.project.app.type.enums.SqlTypeEnums;

import java.util.*;

@Component
@AllArgsConstructor
public class CalciteWhereRewriter {

    private final Map<String, TableDef> buildDico;

    public SqlNode process(SqlSelect select, CalciteAliasResolver aliasResolver, List<UserConditionsDto> userConditionsDtoList) {
        SqlNode combined = select.getWhere();

        boolean isExplored;
        for (UserConditionsDto conditionsDto : userConditionsDtoList){
            isExplored = false;
            // Exploration des tables selon les alias
            for (String schemaTableName : aliasResolver.mapSchemaTableAlias.keySet()) {
                TableDef table = buildDico.get(schemaTableName.toLowerCase());
                // Ajout pour toute les colonnes qui matchs
                for (String columnName : table.columns().keySet()){
                    if (Objects.equals(columnName, conditionsDto.getColumnName())){
                        SqlNode coditions = buildCondition(
                                aliasResolver.getSchemaTableAlias(schemaTableName),
                                columnName,
                                table.columns().get(columnName).type(),
                                conditionsDto.getValue(),
                                conditionsDto.getOperator()
                        );
                        isExplored = true;
                        combined = addConditions(coditions, combined);
                    }
                }
            }
            // Ajout si non explorer
            if (!isExplored){
                SqlNode conditions = buildCondition(
                        aliasResolver.getSchemaTableAlias(conditionsDto.getSchemaTableName()),
                        conditionsDto.getColumnName(),
                        conditionsDto.getColumnType(),
                        conditionsDto.getValue(),
                        conditionsDto.getOperator()
                );
                combined = addConditions(conditions, combined);
            }
        }
        select.setWhere(combined);
        return select;
    }

    private SqlNode addConditions(SqlNode left, SqlNode right) {
        return left == null
                ? right
                : SqlStdOperatorTable.AND.createCall(SqlParserPos.ZERO, left, right);
    }

    private SqlNode buildCondition(String alias, String columnName, SqlTypeEnums columnType, Object value,  SqlOperatorEnums operator) {
        return operator.toSqlOperator().createCall(
                SqlParserPos.ZERO,
                new SqlIdentifier(Arrays.asList(alias, columnName), SqlParserPos.ZERO),
                toSqlLiteral(columnType, value)
        );
    }

    private SqlLiteral toSqlLiteral(SqlTypeEnums type, Object value) {
        return switch (type) {
            case CHARACTER, STRING, UUID -> SqlLiteral.createCharString(
                    value.toString(),
                    SqlParserPos.ZERO
            );
            case BOOLEAN -> SqlLiteral.createBoolean(
                    Boolean.parseBoolean(value.toString()),
                    SqlParserPos.ZERO
            );
            case TIMESTAMP, DATE -> SqlLiteral.createTimestamp(
                    SqlTypeEnums.TIMESTAMP.toSqlTypeName(),
                    new TimestampString(String.valueOf(value)),
                    0,
                    SqlParserPos.ZERO
            );
            case INT, LONG -> SqlLiteral.createExactNumeric(
                    value.toString(),
                    SqlParserPos.ZERO
            );
            default -> throw new SecurityException(
                    ExceptionMessage.SQL_TYPE_FORBIDDEN.getMessage(type)
            );
        };
    }
}
