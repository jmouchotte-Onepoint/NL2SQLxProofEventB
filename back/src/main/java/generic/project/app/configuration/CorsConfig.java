package generic.project.app.configuration;

import java.util.Arrays;

import generic.project.app.configuration.properties.CorsConfigProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@EnableConfigurationProperties(CorsConfigProperties.class)
public class CorsConfig {

    private void addMapping(CorsConfigProperties corsConfigProperties, CorsRegistry registry, String mapping) {
        CorsRegistration corsRegistration = registry.addMapping(mapping)
                .allowCredentials(corsConfigProperties.isAllowCredentials())
                .allowedHeaders(corsConfigProperties.getAllowedHeaders())
                .allowedMethods(corsConfigProperties.getAllowedMethods())
                .allowedOrigins(corsConfigProperties.getAllowedOrigins())
                .maxAge(corsConfigProperties.getMaxAge());
    }

    @Bean
    public WebMvcConfigurer corsConfigurer(@Value("${spring.application.name}") final String applicationName,
                                           CorsConfigProperties corsConfigProperties) {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                if (corsConfigProperties.getAllowedOrigins() == null && corsConfigProperties.getAllowedOriginPatterns() == null) {
                        log.warn("Global CORS configuration skipped. Neither 'generic." + applicationName + ".endpoints.web.cors.allowed-origins' nor 'generic."
                            + applicationName + ".endpoints.web.cors.allowed-origin-patterns' are defined.");
                    return;
                }

                Arrays.stream(corsConfigProperties.getPathMapping())
                        .forEach(mapping -> addMapping(corsConfigProperties, registry, mapping));
                log.info(
                        "Global CORS path mappings {} initialized with [allowCredentials={}, allowedHeaders={}, allowedMethods={}, allowedOrigins={}, allowedOriginPatterns={}, exposedHeaders={}, maxAge={}]",
                        Arrays.toString(corsConfigProperties.getPathMapping()), corsConfigProperties.isAllowCredentials(),
                        Arrays.toString(corsConfigProperties.getAllowedHeaders()), Arrays.toString(corsConfigProperties.getAllowedMethods()),
                        Arrays.toString(corsConfigProperties.getAllowedOrigins()), Arrays.toString(corsConfigProperties.getAllowedOriginPatterns()),
                        Arrays.toString(corsConfigProperties.getAllowedHeaders()), corsConfigProperties.getMaxAge());
            }
        };
    }
}
