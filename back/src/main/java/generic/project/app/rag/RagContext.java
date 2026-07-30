package generic.project.app.rag;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import generic.project.app.rag.dto.TableDto;

import java.util.*;

@Getter
@Setter
@NoArgsConstructor
public class RagContext {

    Set<String> bestTables = new HashSet<>();

    Set<String> bestColumns = new HashSet<>();

    Map<String, String> bestJoins = new HashMap<>();

    Map<String, TableDto> dicoPrompt = new HashMap<>();

    public void addTable(String table) {
        if (table != null && !table.isBlank()) {
            bestTables.add(table);
        }
    }

    public void addColumn(String column) {
        if (column != null && !column.isBlank()) {
            bestColumns.add(column);
        }
    }

    public void addJoin(String left, String right) {
        if (left == null || right == null) {
            return;
        }
        bestJoins.put(left, right);
    }
}