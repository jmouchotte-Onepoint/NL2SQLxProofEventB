package generic.project.app.ollama.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;
import generic.project.app.configuration.properties.LlmProperties;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(LlmProperties.class)
public class LlmConfig {

    private final LlmProperties llmProperties;
    private final ResourceLoader resourceLoader;

    @Bean
    public String systemPromptTemplate() throws IOException {
        return resourceLoader
                .getResource(llmProperties.getSystemPromptPath())
                .getContentAsString(StandardCharsets.UTF_8);
    }

}
