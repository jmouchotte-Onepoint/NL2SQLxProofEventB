package generic.project.app.configuration.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "generic.rag")
public class RagProperties {

    private String dicoPath;

    private String stopwordsPath;

}
