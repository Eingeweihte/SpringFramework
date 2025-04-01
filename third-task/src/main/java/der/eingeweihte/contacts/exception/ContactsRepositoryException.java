package der.eingeweihte.contacts.exception;

public class ContactsRepositoryException extends RuntimeException
{
    public ContactsRepositoryException() { }

    public ContactsRepositoryException(String message)
    {
        super(message);
    }

    public ContactsRepositoryException(String message, Throwable cause)
    {
        super(message, cause);
    }

    public ContactsRepositoryException(Throwable cause)
    {
        super(cause);
    }

    protected ContactsRepositoryException(
        String message,
        Throwable cause,
        boolean enableSuppression,
        boolean writableStackTrace
    )
    {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
