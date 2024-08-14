package der.eingeweihte.studentslist.event.listener;

import der.eingeweihte.studentslist.event.FailureNotificationEvent;
import der.eingeweihte.studentslist.util.PrintFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class FailureNotificationEventListener implements ApplicationListener<FailureNotificationEvent>
{
    private final PrintFormatter printFormatter;

    @Autowired
    public FailureNotificationEventListener(PrintFormatter printFormatter)
    {
        this.printFormatter = printFormatter;
    }

    @Override
    public void onApplicationEvent(FailureNotificationEvent event)
    {
        System.out.println(
            printFormatter.errorFormat(event.getMessage())
        );
    }
}
