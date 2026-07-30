package generic.project.app.configuration.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "generic.ngram")
public class NgramProperties {

    private String tablePath;

    private String columnPath;

}
