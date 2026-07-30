package generic.project.app.ngram.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import generic.project.app.configuration.properties.NgramProperties;

import java.io.IOException;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(NgramProperties.class)
public class NgramConfig {

    private final NgramProperties ngramProperties;
    private final ResourceLoader resourceLoader;

    @Bean
    public NgramIndex tableNgramIndex(ObjectMapper mapper) throws IOException {
        return mapper.readValue(
                resourceLoader.getResource(ngramProperties.getTablePath()).getInputStream(),
                NgramIndex.class
        );
    }

    @Bean
    public Map<String, NgramIndex> columnsNgramIndex(ObjectMapper mapper) throws IOException {
        return mapper.readValue(
                resourceLoader.getResource(ngramProperties.getColumnPath()).getInputStream(),
                new TypeReference<Map<String, NgramIndex>>() {}
        );
    }
}
