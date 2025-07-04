package der.eingeweihte.newsportal.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Aspect
@Component
@Slf4j
public class LoggerAspect
{
    @Pointcut("execution(public * der.eingeweihte.newsportal.controller.*Controller.*(..))")
    public void logRequestPointcut() { }

    @Pointcut("within(der.eingeweihte.newsportal.service..*)")
    public void logServicePointcut() { }

    @Pointcut("within(der.eingeweihte.newsportal.mapper..*)")
    public void logMapperPointcut() { }

    @Before("logRequestPointcut()")
    public void logRequestAdvice(JoinPoint joinPoint)
    {
        if (!log.isDebugEnabled())
            return;

        var requestAttributes = RequestContextHolder.getRequestAttributes();
        Objects.requireNonNull(requestAttributes, "'requestAttributes' is null");
        var request = ((ServletRequestAttributes) requestAttributes).getRequest();

        log.debug(
            "Incoming {} request from [{}] to '{}' on '{}.{}' with parameters [{}]",
            request.getMethod(),
            request.getRemoteAddr(),
            request.getRequestURI(),
            joinPoint.getTarget().getClass().getSimpleName(),
            joinPoint.getSignature().getName(),
            formatRequestParameters(request.getParameterMap())
        );
    }

    @Before("logServicePointcut() || logMapperPointcut()")
    public void logServiceAdvice(JoinPoint joinPoint)
    {
        if (!log.isDebugEnabled())
            return;

        log.debug(
            "Call to '{}.{}' with arguments {}",
            joinPoint.getTarget().getClass().getSimpleName(),
            joinPoint.getSignature().getName(),
            Arrays.toString(joinPoint.getArgs())
        );
    }

    private String formatRequestParameters(Map<String, String[]> parameterMap)
    {
        return parameterMap.entrySet()
                   .stream()
                   .map(
                       entry -> entry.getKey() + "=" + Arrays.toString(entry.getValue())
                   )
                   .collect(
                       Collectors.collectingAndThen(
                           Collectors.joining(", "),
                           result -> result.isEmpty() ? "< none >" : result
                       )
                   );
    }
}
