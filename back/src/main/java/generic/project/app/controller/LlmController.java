package generic.project.app.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import generic.project.app.controller.dto.UserRequestDto;
import generic.project.app.service.LlmService;

@RestController
@RequestMapping("api/public/llm")
@AllArgsConstructor
public class LlmController {

    private final LlmService llmService;

    @PostMapping("/prompt")
    public ResponseEntity<String> getSystemPrompt(@RequestBody UserRequestDto userRequest) {
        return ResponseEntity.ok(llmService.builPrompt(userRequest.getMessage()));
    }

    @PostMapping("/generate")
    public ResponseEntity<String> generateSql(@RequestBody UserRequestDto userRequest) {
        return ResponseEntity.ok(llmService.generateRequest(userRequest.getMessage(), userRequest.getConditions()));
    }
}
