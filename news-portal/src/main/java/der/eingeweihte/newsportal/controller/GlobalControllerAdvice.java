package der.eingeweihte.newsportal.controller;

import der.eingeweihte.newsportal.dto.error.ErrorResponse;
import der.eingeweihte.newsportal.dto.error.MatterError;
import der.eingeweihte.newsportal.exception.AuthenticationException;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@ControllerAdvice
public class GlobalControllerAdvice  // TODO: Handle IllegalArgumentException from PageRequest::of
{
    @ExceptionHandler(exception = { MethodArgumentNotValidException.class })
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
        MethodArgumentNotValidException ex,
        HttpServletRequest request
    )
    {
        return getErrorResponse(
            BAD_REQUEST,
            ex.getBindingResult()
                .getFieldErrors()
                .getFirst()
                .getDefaultMessage(),
            request
        );
    }

    @ExceptionHandler(exception = { ConstraintViolationException.class })
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(
        ConstraintViolationException ex,
        HttpServletRequest request
    )
    {
        return getErrorResponse(
            BAD_REQUEST,
            ex.getConstraintViolations()
                .iterator()
                .next()
                .getMessage(),
            request
        );
    }

    @ExceptionHandler(exception = { EntityNotFoundException.class })
    public ResponseEntity<ErrorResponse> handleNotFoundExceptions(Exception ex, HttpServletRequest request)
    {
        return getErrorResponse(NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(exception = { AuthenticationException.class })
    public ResponseEntity<ErrorResponse> handleUnauthorizedExceptions(Exception ex, HttpServletRequest request)
    {
        return getErrorResponse(UNAUTHORIZED, ex.getMessage(), request);
    }

    private ResponseEntity<ErrorResponse> getErrorResponse(
        HttpStatus status,
        String message,
        HttpServletRequest request
    )
    {
        var errorDto = new MatterError(
            status.value(),
            status.getReasonPhrase(),
            message,
            request.getRequestURI()
        );
        var responseDto = new ErrorResponse(errorDto);

        return ResponseEntity.status(status).body(responseDto);
    }
}
