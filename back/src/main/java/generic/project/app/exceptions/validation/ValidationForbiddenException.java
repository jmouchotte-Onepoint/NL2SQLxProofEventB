package generic.project.app.exceptions.validation;

import lombok.experimental.StandardException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import generic.project.app.exceptions.Abstract4XXException;

@ResponseStatus(HttpStatus.FORBIDDEN)
@StandardException
public class ValidationForbiddenException extends Abstract4XXException {

}
