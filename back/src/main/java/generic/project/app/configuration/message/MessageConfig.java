package generic.project.app.configuration.message;

import generic.project.app.exceptions.ExceptionMessage;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Configuration;

@Configuration
@AllArgsConstructor
public class MessageConfig {

    private final MessageSource messageSource;

    @PostConstruct
    public void config() {
        ExceptionMessage.setMessageSource(messageSource);
    }
}
