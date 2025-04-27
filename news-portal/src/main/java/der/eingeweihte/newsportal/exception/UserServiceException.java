package der.eingeweihte.newsportal.exception;

public class UserServiceException extends RuntimeException
{
    public UserServiceException() { }

    public UserServiceException(String message)
    {
        super(message);
    }

    public UserServiceException(String message, Throwable cause)
    {
        super(message, cause);
    }

    public UserServiceException(Throwable cause)
    {
        super(cause);
    }

    protected UserServiceException(
        String message,
        Throwable cause,
        boolean enableSuppression,
        boolean writableStackTrace
    )
    {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
