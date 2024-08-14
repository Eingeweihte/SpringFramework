package der.eingeweihte.studentslist.event.publisher.impl;

import der.eingeweihte.studentslist.event.FailureNotificationEvent;
import der.eingeweihte.studentslist.event.SuccessNotificationEvent;
import der.eingeweihte.studentslist.event.publisher.NotificationEventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DefaultNotificationEventPublisher implements NotificationEventPublisher
{
    private final ApplicationEventPublisher eventPublisher;

    @Autowired
    public DefaultNotificationEventPublisher(ApplicationEventPublisher eventPublisher)
    {
        this.eventPublisher = eventPublisher;
    }

    public void publishSuccessEvent(final String msg)
    {
        log.debug("Publishing success event: {}", msg);

        var event = new SuccessNotificationEvent(this, msg);
        eventPublisher.publishEvent(event);
    }

    public void publishFailureEvent(final String msg)
    {
        log.debug("Publishing failure event: {}", msg);

        var event = new FailureNotificationEvent(this, msg);
        eventPublisher.publishEvent(event);
    }
}
