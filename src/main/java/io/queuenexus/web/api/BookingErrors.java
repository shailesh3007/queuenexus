package io.queuenexus.web.api;

import io.queuenexus.shared.BusinessProblem;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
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

@RestControllerAdvice(assignableTypes = {BookingApi.class, QueueApi.class, WorkspaceApi.class, StaffOperationsApi.class,
        io.queuenexus.platform.PlatformApi.class, PublicEnquiryApi.class, AccountPasswordApi.class})
class BookingErrors {
    private final ApiProblems problems;

    BookingErrors(ApiProblems problems) { this.problems = problems; }

    @ExceptionHandler(BusinessProblem.class)
    void business(BusinessProblem failure, HttpServletRequest request, HttpServletResponse response) throws IOException {
        problems.write(request, response, HttpStatus.valueOf(failure.status()), failure.code(), failure.getMessage(),
                failure.retryAfterSeconds());
    }

    @ExceptionHandler({ MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            ServletRequestBindingException.class, MethodArgumentTypeMismatchException.class })
    void invalid(HttpServletRequest request, HttpServletResponse response) throws IOException {
        problems.write(request, response, HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "The request is invalid.");
    }

    @ExceptionHandler({ DataAccessResourceFailureException.class, TransientDataAccessException.class,
            CannotCreateTransactionException.class })
    void unavailable(HttpServletRequest request, HttpServletResponse response) throws IOException {
        business(BusinessProblem.unavailable(), request, response);
    }

    @ExceptionHandler(RuntimeException.class)
    void internal(RuntimeException failure, HttpServletRequest request, HttpServletResponse response) throws IOException {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException database && database.getSQLState() != null
                    && database.getSQLState().startsWith("08")) {
                unavailable(request, response);
                return;
            }
        }
        problems.write(request, response, HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "The request could not be completed.");
    }
}
