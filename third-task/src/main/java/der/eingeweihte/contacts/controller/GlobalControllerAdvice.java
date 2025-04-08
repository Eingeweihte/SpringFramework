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

@ControllerAdvice
@Slf4j
public class GlobalControllerAdvice
{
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

    @ExceptionHandler(Exception.class)
    public ModelAndView handleExceptions(Exception ex, HttpServletRequest request, HttpServletResponse response)
    {
        log.debug("Caught unexpected exception - {}: {}", ex.getClass().getSimpleName(), ex.getMessage());
        log.error("Caught unexpected exception: {}", ex.getClass().getSimpleName(), ex);

        return getErrorModelAndView(ex, INTERNAL_SERVER_ERROR, request, response);
    }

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
