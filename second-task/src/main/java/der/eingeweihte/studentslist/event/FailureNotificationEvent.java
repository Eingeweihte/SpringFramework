package der.eingeweihte.studentslist.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.Clock;

@Getter
public class FailureNotificationEvent extends ApplicationEvent
{
    private final String message;

    public FailureNotificationEvent(Object source, String message)
    {
        super(source);
        this.message = message;
    }

    public FailureNotificationEvent(Object source, Clock clock, String message)
    {
        super(source, clock);
        this.message = message;
    }
}
