package generic.project.app.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import generic.project.app.controller.dto.UserRequestDto;
import generic.project.app.service.ValidationService;

@RestController
@RequestMapping("api/public/validate")
@AllArgsConstructor
public class ValidationController {

    private final ValidationService validationService;

    @PostMapping
    public ResponseEntity<String> validateAndCompleteSql(@RequestBody UserRequestDto userRequest) {
        return ResponseEntity.ok(validationService.validateAndAddConditions(userRequest.getMessage(), userRequest.getConditions()));
    }

}
