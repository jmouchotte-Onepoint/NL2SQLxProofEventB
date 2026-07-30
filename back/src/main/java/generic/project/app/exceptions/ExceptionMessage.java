package generic.project.app.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

@Getter
@AllArgsConstructor
public enum ExceptionMessage {
  QUERY_BAD_FORMAT("query.bad_format"),
  OPERATION_FORBIDDEN("operation.forbidden"),
  DATA_FORBIDDEN("data.forbidden"),
  CONDITIONS_BAD_FORMAT("conditions.bad_format"),
  SQL_TYPE_FORBIDDEN("sqlType.forbidden");

  private static MessageSource messageSource;
  private final String code;

  public static void setMessageSource(MessageSource messageSource) {
    ExceptionMessage.messageSource = messageSource;
  }

  public String getMessage(Object... args) {
    return messageSource.getMessage(this.code, args, LocaleContextHolder.getLocale());
  }

}
