package der.eingeweihte.studentslist.event.publisher;

public interface NotificationEventPublisher
{
    void publishSuccessEvent(final String msg);

    void publishFailureEvent(final String msg);
}
