package generic.project.app.calcite.rewriter;

import lombok.AllArgsConstructor;
import org.apache.calcite.sql.*;
import org.apache.calcite.sql.parser.SqlParserPos;
import org.apache.calcite.sql.util.SqlBasicVisitor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@AllArgsConstructor
public class CaciteOrderBySelectRewriter {

    public static void process(SqlNode root, SqlSelect select) {

        //Récuperation des "colonnes" du OrderBy
        List<SqlNode> orderByCols = extractOrderBy(root);
        if (orderByCols.isEmpty()) return;

        //Récupération de tous les "colonnes" du selects
        Set<String> existing = new HashSet<>();
        for (SqlNode selectElement : select.getSelectList()) {
            existing.add(selectElement.toString());
        }

        SqlNodeList newSelect = new SqlNodeList(SqlParserPos.ZERO);
        newSelect.addAll(select.getSelectList());
        for (SqlNode expr : orderByCols) {
            String key = expr.toString();
            // Ajout des nouvelles colonnes
            if (!existing.contains(key)) {
                newSelect.add(expr);
            }
        }
        select.setSelectList(newSelect);
    }

    private static List<SqlNode> extractOrderBy(SqlNode root) {
        List<SqlNode> result = new ArrayList<>();
        root.accept(new SqlBasicVisitor<Void>() {
            @Override
            public Void visit(SqlCall call) {
                if (call instanceof SqlOrderBy orderBy) {
                    // Récuération des colonnes pour le OrderBy
                    for (SqlNode orderNode : orderBy.orderList) {
                        result.add(getColumnNode(orderNode));
                    }
                }
                return super.visit(call);
            }
        });
        return result;
    }

    private static SqlNode getColumnNode(SqlNode node) {
        if (node instanceof SqlBasicCall call) {
            SqlOperator op = call.getOperator();
            // Récupération de la colonne
            if (op.getKind() == SqlKind.DESCENDING) {
                return call.operand(0);
            }
        }
        return node;
    }
}
