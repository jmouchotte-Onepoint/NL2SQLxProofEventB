package generic.project.app.type.mapper;

import lombok.experimental.UtilityClass;
import generic.project.app.rag.dto.ColumnDto;
import generic.project.app.type.dico.ColumnDef;

@UtilityClass
public class ColumnMapper {

    public static ColumnDto toColmunDto(ColumnDef columnDef){
        ColumnDto columnDto = new ColumnDto();
        columnDto.setDescription(columnDef.description());
        columnDto.setType(columnDef.type().toString());
        return columnDto;
    }

}
