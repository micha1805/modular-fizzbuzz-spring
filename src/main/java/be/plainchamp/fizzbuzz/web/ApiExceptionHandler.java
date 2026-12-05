package be.plainchamp.fizzbuzz.web;

import be.plainchamp.fizzbuzz.domain.FizzBuzzValidationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.Map;

/**
 * Turns domain validation into an RFC 7807 problem for the JSON API only.
 * The page catches the same exception and re-renders the form.
 */
@RestControllerAdvice(assignableTypes = FizzBuzzApiController.class)
public final class ApiExceptionHandler {

    @ExceptionHandler(FizzBuzzValidationException.class)
    public ProblemDetail invalid(FizzBuzzValidationException exception, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setTitle("Invalid FizzBuzz request");
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errors", exception.rejections().stream()
                .map(rejection -> Map.of(
                        "field", rejection.field(),
                        "message", rejection.message()))
                .toList());
        return problem;
    }
}
