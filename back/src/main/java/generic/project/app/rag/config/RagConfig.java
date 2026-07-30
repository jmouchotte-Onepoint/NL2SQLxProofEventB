package generic.project.app.rag.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;
import org.springframework.util.StreamUtils;
import org.yaml.snakeyaml.Yaml;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import generic.project.app.configuration.properties.RagProperties;
import generic.project.app.type.dico.TableDef;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(RagProperties.class)
public class RagConfig {

    private final RagProperties ragProperties;
    private final ResourceLoader resourceLoader;

    @Bean
    public Map<String, TableDef> buildDico(ObjectMapper mapper) throws IOException {
        Yaml yaml = new Yaml();
        Map<String, Object> raw = yaml.load(
                resourceLoader.getResource(ragProperties.getDicoPath()).getInputStream()
        );
        return mapper.convertValue(raw, new TypeReference<>() {});
    }

    @Bean
    public Set<String> stopwords() throws IOException {
        String content = StreamUtils.copyToString(
                resourceLoader.getResource(ragProperties.getStopwordsPath()).getInputStream(),
                StandardCharsets.UTF_8
        );
        return Arrays.stream(content.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

}
