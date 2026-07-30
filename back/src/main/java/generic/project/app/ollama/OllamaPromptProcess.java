package generic.project.app.ollama;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import generic.project.app.rag.dto.ColumnDto;
import generic.project.app.rag.dto.TableDto;
import generic.project.app.rag.RagContext;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class OllamaPromptProcess {

    private static final String SCHEMA_PLACEHOLDER = "{SCHEMAS}";
    private final String systemPromptTemplate;

    public String getSystemPrompt(RagContext ragContext) {
        return systemPromptTemplate.replace(SCHEMA_PLACEHOLDER, formatDicoPrompt(ragContext));
    }

    private String formatDicoPrompt(RagContext ragContext) {
        StringBuilder sb = new StringBuilder();
        ragContext.getDicoPrompt().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> appendTable(sb, entry));
        return sb.toString().stripTrailing();
    }

    private void appendTable(StringBuilder sb, Map.Entry<String, TableDto> entry) {
        String tableName = entry.getKey();
        TableDto table = entry.getValue();

        sb.append("TABLE ").append(tableName).append('\n');
        Map<String, ColumnDto> columns = table.getColumns();
        Map<String, String> joins = table.getJoins();

        columns.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(col -> appendColumn(sb, col, joins));

        sb.append('\n');
    }

    private void appendColumn(StringBuilder sb, Map.Entry<String, ColumnDto> col,  Map<String, String> joins) {
        String colName = col.getKey();
        ColumnDto column = col.getValue();
        sb.append("  ").append(colName);
        String type = column.getType();
        // Ajout du type
        if (type != null) {
            sb.append(" (").append(type).append(')');
        }
        // Ajout description si mentionnée
        String description = column.getDescription();
        if (description != null && !description.isBlank()) {
            sb.append(" - ").append(description);
        }
        // Ajout des Joins / colonnes
        String join = joins.get(colName);
        if (join != null) {
            sb.append(" -> JOIN: ").append(join);
        }

        sb.append('\n');
    }

}
