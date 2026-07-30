package generic.project.app.calcite;

import lombok.extern.slf4j.Slf4j;
import org.apache.calcite.schema.SchemaPlus;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.SqlOrderBy;
import org.apache.calcite.sql.SqlSelect;
import org.apache.calcite.sql.dialect.AnsiSqlDialect;
import org.apache.calcite.sql.parser.SqlParser;
import org.apache.calcite.sql.util.SqlString;
import org.apache.calcite.tools.FrameworkConfig;
import org.apache.calcite.tools.Frameworks;
import org.apache.calcite.tools.Planner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import generic.project.app.calcite.rewriter.CaciteOrderBySelectRewriter;
import generic.project.app.calcite.rewriter.CalciteWhereRewriter;
import generic.project.app.calcite.resolver.CalciteOperatorResolver;
import generic.project.app.calcite.resolver.CalciteAliasResolver;
import generic.project.app.exceptions.ExceptionMessage;
import generic.project.app.exceptions.validation.ValidationForbiddenException;
import generic.project.app.exceptions.validation.ValidationStructureException;
import generic.project.app.type.dico.TableDef;
import generic.project.app.controller.dto.UserConditionsDto;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@Transactional(readOnly = true)
public class CalciteProcess {

    private final CalciteWhereRewriter sqlWhereRewriter;
    private final FrameworkConfig calciteConfig;

    public CalciteProcess(CalciteWhereRewriter sqlWhereRewriter, Map<String, TableDef> buildDico) {
        this.sqlWhereRewriter = sqlWhereRewriter;
        SchemaPlus rootSchema = CalciteSchemaBuilder.buildSchemaFromDico(buildDico);
        this.calciteConfig = Frameworks.newConfigBuilder()
                                       .parserConfig(SqlParser.config().withCaseSensitive(false))
                                       .defaultSchema(rootSchema)
                                       .build();
    }

    public String process(String sql, List<UserConditionsDto> conditionsDtos) {

        try (Planner planner = Frameworks.getPlanner(calciteConfig)) {
            SqlNode parsed = parseSafely(planner, sql);

            // 1. Validation des opérations SQL interdites
            parsed.accept(new CalciteOperatorResolver());
            SqlSelect select = extractSelect(parsed);

            // 2. Ajouter les Selects Manquants pour les Orders Bys
            CaciteOrderBySelectRewriter.process(parsed, select);

            // 3. Ajout des conditions supplémentaires
            if (!conditionsDtos.isEmpty()){
                CalciteAliasResolver aliasResolver = new CalciteAliasResolver();
                select.accept(aliasResolver);
                parsed = sqlWhereRewriter.process(select, aliasResolver, conditionsDtos);
            }

            // 4. Validation du schéma, des tables et des colonnes
            SqlNode validated = planner.validate(parsed);
            planner.rel(validated);

            SqlString sqlString = parsed.toSqlString(AnsiSqlDialect.DEFAULT);
            return sqlString.getSql();

        } catch (ValidationForbiddenException | ValidationStructureException e) {
            throw e;
        } catch (Exception e) {
            throw new ValidationForbiddenException(e);
        }
    }

    private SqlNode parseSafely(Planner planner, String sql) {
        try {
            return planner.parse(sql);
        } catch (Exception e) {
            throw new ValidationStructureException(ExceptionMessage.QUERY_BAD_FORMAT.getMessage());
        }
    }

    private SqlSelect extractSelect(SqlNode parsed) {
        return switch (parsed) {
            case SqlOrderBy orderBy -> (SqlSelect) orderBy.query;
            case SqlSelect select   -> select;
            default -> throw new ValidationForbiddenException(ExceptionMessage.OPERATION_FORBIDDEN.getMessage(parsed.getKind()));
        };
    }
}
