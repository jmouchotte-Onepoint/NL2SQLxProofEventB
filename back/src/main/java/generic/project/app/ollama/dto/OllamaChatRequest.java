package generic.project.app.ollama.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
@Builder
public class OllamaChatRequest {

    private String model;

    private List<Message> messages;

    private boolean stream;

    private boolean think;

    private Map<String, Object> options;

    @Getter
    @Builder
    public static class Message {

        private String role;

        private String content;
    }
}
