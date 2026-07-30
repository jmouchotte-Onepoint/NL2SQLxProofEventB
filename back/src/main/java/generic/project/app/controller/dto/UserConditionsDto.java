package generic.project.app.controller.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonPOJOBuilder;
import generic.project.app.type.enums.SqlOperatorEnums;
import generic.project.app.type.enums.SqlTypeEnums;

@Getter
@Builder
@JsonDeserialize(builder = UserConditionsDto.UserConditionsDtoBuilder.class)
public class UserConditionsDto {

    private final String schemaTableName;

    private final SqlTypeEnums columnType;

    @NonNull
    private final String columnName;

    @NonNull
    private final SqlOperatorEnums operator;

    @NonNull
    private final Object value;

    @JsonPOJOBuilder(withPrefix = "")
    public static class UserConditionsDtoBuilder {
    }
}
