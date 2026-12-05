package io.queuenexus.web.api;

import io.queuenexus.shared.BusinessProblem;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MethodArgumentNotValidException;

@RestControllerAdvice(assignableTypes = {BookingApi.class, QueueApi.class, WorkspaceApi.class})
class BookingErrors {
    private final ApiProblems problems;

    BookingErrors(ApiProblems problems) { this.problems = problems; }

    @ExceptionHandler(BusinessProblem.class)
    void business(BusinessProblem failure, HttpServletResponse response) throws IOException {
        problems.write(response, HttpStatus.valueOf(failure.status()), failure.code(), failure.getMessage());
    }

    @ExceptionHandler({ MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            ServletRequestBindingException.class, MethodArgumentTypeMismatchException.class })
    void invalid(HttpServletResponse response) throws IOException {
        problems.write(response, HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "The request is invalid.");
    }

    @ExceptionHandler({ DataAccessResourceFailureException.class, TransientDataAccessException.class,
            CannotCreateTransactionException.class })
    void unavailable(HttpServletResponse response) throws IOException {
        business(BusinessProblem.unavailable(), response);
    }

    @ExceptionHandler(RuntimeException.class)
    void internal(HttpServletResponse response) throws IOException {
        problems.write(response, HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "The request could not be completed.");
    }
}
