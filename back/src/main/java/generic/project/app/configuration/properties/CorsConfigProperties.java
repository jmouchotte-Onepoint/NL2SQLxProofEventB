package generic.project.app.configuration.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConditionalOnProperty("spring.application.name")
@ConfigurationProperties(prefix = "generic.endpoints.web.cors")
public class CorsConfigProperties {

    private String[] pathMapping;

    private boolean allowCredentials;

    private String[] allowedHeaders;

    private String[] allowedMethods;

    private String[] allowedOrigins;

    private String[] allowedOriginPatterns;

    private long maxAge;
}
