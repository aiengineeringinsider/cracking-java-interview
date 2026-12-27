package lab12;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** One place that changes an exception into an answer. TODO: a problem detail for each error. */
@RestControllerAdvice
class Errors extends ResponseEntityExceptionHandler {}
