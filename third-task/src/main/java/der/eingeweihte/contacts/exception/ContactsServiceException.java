package der.eingeweihte.contacts.exception;

public class ContactsServiceException extends RuntimeException
{
    public ContactsServiceException() { }

    public ContactsServiceException(String message)
    {
        super(message);
    }

    public ContactsServiceException(String message, Throwable cause)
    {
        super(message, cause);
    }

    public ContactsServiceException(Throwable cause)
    {
        super(cause);
    }

    protected ContactsServiceException(
        String message,
        Throwable cause,
        boolean enableSuppression,
        boolean writableStackTrace
    )
    {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
