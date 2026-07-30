package generic.project.app.controller.dto;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UserRequestDto {

    @NonNull
    private String message;

    private List<UserConditionsDto> conditions;

}
