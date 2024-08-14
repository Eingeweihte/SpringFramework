package der.eingeweihte.studentslist.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.Clock;

@Getter
public class SuccessNotificationEvent extends ApplicationEvent
{
    private final String message;

    public SuccessNotificationEvent(Object source, String message)
    {
        super(source);
        this.message = message;
    }

    public SuccessNotificationEvent(Object source, Clock clock, String message)
    {
        super(source, clock);
        this.message = message;
    }
}
