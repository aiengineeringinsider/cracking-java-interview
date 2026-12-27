package lab12;

import java.util.*;
import org.slf4j.*;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** One place that changes an exception into an answer: a problem detail (RFC 9457). */
@RestControllerAdvice
class Errors extends ResponseEntityExceptionHandler {  // The parent knows the errors of Spring
    private static final Logger LOG = LoggerFactory.getLogger(Errors.class);

    @ExceptionHandler ProblemDetail notFound(Problems.NotFound e) {
        return problem(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler ProblemDetail conflict(Problems.Conflict e) {
        return problem(HttpStatus.CONFLICT, e);
    }

    @ExceptionHandler ProblemDetail reused(Problems.KeyReused e) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, e);
    }

    /** The client gets a number, and the log has the details. */
    @ExceptionHandler ProblemDetail unknown(Exception e) {
        var number = UUID.randomUUID();
        LOG.error("error {}", number, e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
            "Tell us the number " + number);
    }

    /** @Valid found errors: name each field. */
    @Override protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status,
            WebRequest request) {
        var fields = new TreeMap<String, String>();
        for (var error : e.getFieldErrors())
            fields.put(error.getField(), error.getDefaultMessage());
        e.getBody().setProperty("fields", fields);
        return handleExceptionInternal(e, e.getBody(), headers, status, request);
    }

    private static ProblemDetail problem(HttpStatus status, Exception e) {
        return ProblemDetail.forStatusAndDetail(status, e.getMessage());
    }
}
