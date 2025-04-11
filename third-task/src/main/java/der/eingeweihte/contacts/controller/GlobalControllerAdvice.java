package der.eingeweihte.contacts.controller;

import der.eingeweihte.contacts.exception.ContactsServiceException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;

import static org.springframework.http.HttpStatus.*;

/**
 * This is the global exception handler responsible for handling error status code responses. It contains several
 * {@link ExceptionHandler @ExceptionHandler} methods, each designed for specific multitude of exceptions related to the
 * HTTP status code. These exception-handler methods returns a {@link ModelAndView} instance, which contains a set of
 * attributes related to the {@code error} view.
 *
 * @see #getErrorModelAndView(Exception, HttpStatus, HttpServletRequest, HttpServletResponse)
 */
@ControllerAdvice
@Slf4j
public class GlobalControllerAdvice
{
    /**
     * Intended for global exception handling, which must be represented as HTTP {@code 400 Bad Request}. <br />
     * List of such exceptions:
     * <ul>
     *   <li>{@link ContactsServiceException}</li>
     * </ul>
     *
     * @return {@link ModelAndView} instance that contains {@code error} view and related attributes.
     */
    @ExceptionHandler({ ContactsServiceException.class })
    public ModelAndView handleBadRequestExceptions(
        Exception ex,
        HttpServletRequest request,
        HttpServletResponse response
    )
    {
        log.debug("Caught 'Bad Request' exception - {}: {}", ex.getClass().getSimpleName(), ex.getMessage());

        return getErrorModelAndView(ex, BAD_REQUEST, request, response)
                   .addObject("cause", request.getRequestURI());
    }

    /**
     * Intended for global exception handling, which must be represented as HTTP {@code 404 Not Found}. <br />
     * List of such exceptions:
     * <ul>
     *   <li>{@link NoResourceFoundException}</li>
     *   <li>{@link MethodArgumentTypeMismatchException}</li>
     * </ul>
     *
     * @return {@link ModelAndView} instance that contains {@code error} view and related attributes.
     */
    @ExceptionHandler({ NoResourceFoundException.class, MethodArgumentTypeMismatchException.class })
    public ModelAndView handleNotFoundExceptions(
        Exception ex,
        HttpServletRequest request,
        HttpServletResponse response
    )
    {
        log.debug("Caught 'Not Found' exception - {}: {}", ex.getClass().getSimpleName(), ex.getMessage());

        return getErrorModelAndView(ex, NOT_FOUND, request, response)
                   .addObject("message", "Nothing found by your request");
    }

    /**
     * Intended for global exception handling, which must be represented as HTTP {@code 405 Method Not Allowed}. <br />
     * List of such exceptions:
     * <ul>
     *   <li>{@link HttpRequestMethodNotSupportedException}</li>
     * </ul>
     *
     * @return {@link ModelAndView} instance that contains {@code error} view and related attributes.
     */
    @ExceptionHandler({ HttpRequestMethodNotSupportedException.class })
    public ModelAndView handleMethodNotAllowedExceptions(
        Exception ex,
        HttpServletRequest request,
        HttpServletResponse response
    )
    {
        log.debug("Caught 'Method Not Allowed' exception - {}: {}", ex.getClass().getSimpleName(), ex.getMessage());

        return getErrorModelAndView(ex, METHOD_NOT_ALLOWED, request, response);
    }

    /**
     * Intended for global exception handling, which must be represented as HTTP {@code 500 Internal Server Error}.
     * It is the rest of exceptions, which do not match the specific multitudes.
     *
     * @return {@link ModelAndView} instance that contains {@code error} view and related attributes.
     */
    @ExceptionHandler(Exception.class)
    public ModelAndView handleExceptions(Exception ex, HttpServletRequest request, HttpServletResponse response)
    {
        log.debug("Caught unexpected exception - {}: {}", ex.getClass().getSimpleName(), ex.getMessage());
        log.error("Caught unexpected exception: {}", ex.getClass().getSimpleName(), ex);

        return getErrorModelAndView(ex, INTERNAL_SERVER_ERROR, request, response);
    }

    /**
     * @return {@link ModelAndView}, which contains set of default attributes related to the {@code error} view.
     */
    private ModelAndView getErrorModelAndView(
        Exception ex,
        HttpStatus status,
        HttpServletRequest request,
        HttpServletResponse response
    )
    {
        var modelAndView = new ModelAndView("error")
                               .addObject("status", status.value())
                               .addObject("error", status.getReasonPhrase())
                               .addObject("timestamp", LocalDateTime.now())
                               .addObject("path", request.getRequestURI())
                               .addObject("message", ex.getMessage());

        var stringWriter = new StringWriter();
        var printWriter = new PrintWriter(stringWriter);
        ex.printStackTrace(printWriter);
        modelAndView.addObject("trace", stringWriter.toString());

        response.setStatus(status.value());

        return modelAndView;
    }
}
