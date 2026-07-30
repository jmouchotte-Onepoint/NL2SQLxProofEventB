package generic.project.app.exceptions.validation;

import lombok.experimental.StandardException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import generic.project.app.exceptions.Abstract4XXException;

@ResponseStatus(HttpStatus.BAD_REQUEST)
@StandardException
public class ValidationStructureException extends Abstract4XXException {

}
