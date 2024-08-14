package der.eingeweihte.studentslist.event.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ApplicationFailedEventListener implements ApplicationListener<ApplicationFailedEvent>
{
    @Override
    public void onApplicationEvent(ApplicationFailedEvent event)
    {
        log.error("Application is fails to start: {}", event.getException().getMessage());
        log.debug("Application is fails to start ", event.getException());
    }
}
