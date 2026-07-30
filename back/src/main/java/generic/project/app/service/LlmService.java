package generic.project.app.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import generic.project.app.controller.dto.UserConditionsDto;
import generic.project.app.ollama.OllamaProcess;
import generic.project.app.ollama.OllamaPromptProcess;
import generic.project.app.rag.RagContext;
import generic.project.app.rag.RagProcess;

import java.util.List;

@Service
@AllArgsConstructor
public class LlmService {

    private final RagProcess ragProcessor;
    private final OllamaPromptProcess promptProcess;
    private final OllamaProcess ollamaProcess;
    private final ValidationService validationService;

    public String builPrompt(String question){
        RagContext ragContext = ragProcessor.getBestTableColumnJoinsFromQuestion(question);
        return promptProcess.getSystemPrompt(ragContext);
    }

    public String generateRequest(String question, List<UserConditionsDto> conditionsDtos){
        RagContext ragContext = ragProcessor.getBestTableColumnJoinsFromQuestion(question);
        String systemPrompt = promptProcess.getSystemPrompt(ragContext);
        String sqlRequest = ollamaProcess.generateSQLChat(systemPrompt, question);
        return validationService.validateAndAddConditions(sqlRequest, conditionsDtos);
    }
}
