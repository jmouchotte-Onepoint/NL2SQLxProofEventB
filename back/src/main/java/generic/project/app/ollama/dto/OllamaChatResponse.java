package generic.project.app.ollama.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OllamaChatResponse {

    private Message message;

    private Long totalDuration;

    private Long loadDuration;

    private Integer promptEvalCount;

    private Long promptEvalDuration;

    private Integer evalCount;

    private Long evalDuration;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class Message {

        private String role;

        private String content;
    }
}
