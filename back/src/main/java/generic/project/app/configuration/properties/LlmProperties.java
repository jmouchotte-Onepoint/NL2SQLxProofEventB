package generic.project.app.configuration.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "generic.llm")
public class LlmProperties {

    private String ollamaUrl;

    private String model;

    private String systemPromptPath;

    private int maxTokens;

    private int temperature;

    private String timeout;

    private String userPrompt;

}
