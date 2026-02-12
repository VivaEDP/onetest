package hi.onetest.security;

import hi.onetest.exception.ApplicationException;
import hi.onetest.exception.ResourceNotFoundException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

import static lombok.AccessLevel.PACKAGE;
import static lombok.AccessLevel.PRIVATE;

@Slf4j
@RestControllerAdvice
@AllArgsConstructor(access = PACKAGE)
@FieldDefaults(level = PRIVATE, makeFinal = true)
final class GlobalExceptionHandler {

    private static ResponseEntity<ErrorResponse> getResponseEntity(String ex, String ex1, HttpStatus ex2) {
        ErrorResponse errorResponse = new ErrorResponse(
                ex,
                ex1,
                LocalDateTime.now()
        );

        return new ResponseEntity<>(errorResponse, ex2);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {
        log.info("Resource not found: {}", ex.getMessage());
        log.trace("Resource not found!", ex);
        return getResponseEntity(ex.getErrorCode(), ex.getMessage(), ex.getHttpStatus());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleMissingServletRequestParameterException(MissingServletRequestParameterException ex) {
        return getResponseEntity(String.valueOf(HttpStatus.BAD_REQUEST.value()), ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ApplicationException.class)
    ResponseEntity<ErrorResponse> handleApplicationException(ApplicationException ex) {
        return getResponseEntity(ex.getErrorCode(), ex.getMessage(), ex.getHttpStatus());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    ErrorResponse handleException(Exception ex) {
//        log.debug("error", ex);
        ex.printStackTrace();
        return new ErrorResponse("000000", "Internal Server Error", LocalDateTime.now());
    }

    @Data
    @FieldDefaults(level = PRIVATE, makeFinal = true)
    static class ErrorResponse {
        String code;
        String message;
        LocalDateTime timestamp;
    }
}
