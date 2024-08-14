package der.eingeweihte.studentslist.event.listener;

import der.eingeweihte.studentslist.event.SuccessNotificationEvent;
import der.eingeweihte.studentslist.util.PrintFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class SuccessNotificationEventListener implements ApplicationListener<SuccessNotificationEvent>
{
    private final PrintFormatter printFormatter;

    @Autowired
    public SuccessNotificationEventListener(PrintFormatter printFormatter)
    {
        this.printFormatter = printFormatter;
    }

    @Override
    public void onApplicationEvent(SuccessNotificationEvent event)
    {
        System.out.println(
            printFormatter.infoFormat(event.getMessage())
        );
    }
}
