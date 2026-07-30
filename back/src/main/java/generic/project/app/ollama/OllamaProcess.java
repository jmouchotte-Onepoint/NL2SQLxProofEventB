package generic.project.app.ollama;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import generic.project.app.configuration.properties.LlmProperties;
import generic.project.app.ollama.dto.OllamaChatRequest;
import generic.project.app.ollama.dto.OllamaChatResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@EnableConfigurationProperties(LlmProperties.class)
public class OllamaProcess {

    private static final String CHAT_PATH = "/api/chat";
    private static final String CONTENT_TYPE = "Content-Type";

    private final LlmProperties llmProperties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public OllamaProcess(LlmProperties llmProperties, ObjectMapper objectMapper) {
        this.llmProperties = llmProperties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(Long.parseLong(llmProperties.getTimeout())))
                .build();
    }

    public String generateSQLChat(String systemPrompt, String question) {
        OllamaChatRequest request = OllamaChatRequest.builder()
                .model(llmProperties.getModel())
                .messages(List.of(
                        OllamaChatRequest.Message.builder().role(OllamaEnum.SYSTEM.getValue()).content(systemPrompt).build(),
                        OllamaChatRequest.Message.builder().role(OllamaEnum.USER.getValue()).content(llmProperties.getUserPrompt() + question).build()
                ))
                .stream(false)
                .think(false)
                .options(Map.of(OllamaEnum.TEMPERATURE.getValue(), llmProperties.getTemperature(), OllamaEnum.NUM_PREDICT.getValue(), llmProperties.getMaxTokens()))
                .build();
        try {
            String body = post(llmProperties.getOllamaUrl() + CHAT_PATH, request);
            OllamaChatResponse response = objectMapper.readValue(body, OllamaChatResponse.class);
            return response.getMessage().getContent();
        } catch (IOException | InterruptedException e) {
            log.error("Ollama chat request failed", e);
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            return "Error";
        }
    }

    private String post(String url, Object payload) throws IOException, InterruptedException {
        String json = objectMapper.writeValueAsString(payload);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header(CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .timeout(Duration.ofSeconds(Long.parseLong(llmProperties.getTimeout())))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString()).body();
    }
}
