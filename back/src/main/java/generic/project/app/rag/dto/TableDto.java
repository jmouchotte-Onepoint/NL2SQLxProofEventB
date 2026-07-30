package generic.project.app.rag.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
public class TableDto {

    String name;

    String description;

    Map<String, ColumnDto> columns = new HashMap<>();

    Map<String, String> joins = new HashMap<>();

    public void addColumn(String name, ColumnDto column) {
        if (name == null || column == null) {
            return;
        }
        columns.put(name, column);
    }

    public void addJoin(String table, String condition) {
        if (table == null || condition == null) {
            return;
        }
        joins.put(table, condition);
    }
}