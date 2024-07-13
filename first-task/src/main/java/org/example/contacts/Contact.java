package org.example.contacts;

import java.util.Objects;

/**
 * POJO class that describe contact instance
 * <p />
 *
 * Consists of:
 * <ul>
 *     <li>{@code String fullName}</li>
 *     <li>{@code String phoneNumber}</li>
 *     <li>{@code String email}</li>
 * </ul>
 */
public class Contact
{
    private static final String UNKNOWN_STR = "unknown";

    private String fullName;
    private String phoneNumber;
    private String email;

    public Contact() { }

    public Contact(String fullName, String phoneNumber, String email)
    {
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    public String getFullName()
    {
        return fullName;
    }

    public void setFullName(String fullName)
    {
        this.fullName = fullName;
    }

    public String getPhoneNumber()
    {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber)
    {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    /**
     * @return {@code true} - if none of fields is {@code null}
     */
    public boolean isAllPropsFilledIn()
    {
        try
        {
            var fields = this.getClass().getDeclaredFields();
            for (var field : fields)
            {
                if (field.get(this) == null)
                    return false;
            }
        }
        catch (IllegalAccessException ignored) { }  // Fields is always accessible

        return true;
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o)
            return true;

        if (!(o instanceof Contact contact))
            return false;

        return Objects.equals(fullName, contact.fullName)
                   && Objects.equals(phoneNumber, contact.phoneNumber)
                   && Objects.equals(email, contact.email);
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(fullName, phoneNumber, email);
    }

    @Override
    public String toString()
    {
        return String.format("%s | %s | %s",
            validateProps(fullName), validateProps(phoneNumber), validateProps(email));
    }

    public String toCsvLikeString()
    {
        return String.format("%s;%s;%s",
            validateProps(fullName), validateProps(phoneNumber), validateProps(email));
    }

    private String validateProps(String prop)
    {
        return prop != null ? prop : UNKNOWN_STR;
    }
}
