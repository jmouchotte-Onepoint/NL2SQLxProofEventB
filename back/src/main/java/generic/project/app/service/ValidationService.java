package generic.project.app.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import generic.project.app.calcite.CalciteProcess;
import generic.project.app.controller.dto.UserConditionsDto;
import generic.project.app.utils.SqlUtils;

import java.util.List;

@Service
@AllArgsConstructor
public class ValidationService {

    private final CalciteProcess calciteProcess;

    public String validateAndAddConditions(String sql, List<UserConditionsDto> conditionsDtos) {
        sql = getValidateStructureQuery(sql);
        return calciteProcess.process(sql, conditionsDtos);
    }

    private String getValidateStructureQuery(String sql){
        sql = SqlUtils.removeLastSemicolon(sql);
        sql = SqlUtils.replaceIlikeToLike(sql);
        return SqlUtils.updateLowerConditions(sql);
    }
}
