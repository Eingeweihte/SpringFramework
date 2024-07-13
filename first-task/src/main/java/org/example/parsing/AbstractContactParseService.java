package org.example.parsing;

import java.util.regex.Pattern;

/**
 * @param <I> input data type
 * @param <R> returned result type
 */
public abstract class AbstractContactParseService<I, R> implements ParseService<I, R>
{
    protected static final Pattern EMAIL_PATTERN =
        Pattern.compile("[A-Za-z0-9]+@[A-Za-z]+\\.[A-Za-z]+");

    protected static final Pattern PHONE_PATTERN =
        Pattern.compile("^(8|\\+?7)[0-9]{10}$");

    /**
     * @throws ParseException
     *         if some problem was occurred
     */
    @Override
    public abstract R parse(I parseData) throws ParseException;

    public static boolean isCorrectPhoneNumber(String phoneNumber)
    {
        return PHONE_PATTERN.matcher(phoneNumber).matches();
    }

    public static boolean isCorrectEmail(String email)
    {
        return EMAIL_PATTERN.matcher(email).matches();
    }
}
