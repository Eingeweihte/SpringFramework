package der.eingeweihte.studentslist.event.publisher;

public interface NotificationEventPublisher
{
    public void publishSuccessEvent(final String msg);

    public void publishFailureEvent(final String msg);
}
