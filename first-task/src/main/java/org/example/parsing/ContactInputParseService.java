package org.example.parsing;

import org.example.contacts.Contact;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Service
public class ContactInputParseService extends AbstractContactParseService<String, Contact>
{
    public final ApplicationContext context;

    @Autowired
    public ContactInputParseService(ApplicationContext context)
    {
        this.context = context;
    }

    /**
     * It is assumed that user input format is:
     * <blockquote><pre>
     * <prop>; <prop>; <prop>
     * </pre></blockquote>
     * where {@code <prop>} is {@code {<name> | <phone_number> | <email_address>}}
     * <p />
     * where {@code <name>} is non-blank, {@code  <phone_number>} and {@code <email_address>} are correct
     * <p />
     *
     * Examples:
     * <blockquote><pre>
     * User-kRjI; +72921388264; 3KCJvb8rTz@somemail.xyz
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * +72921388264; User-kRjI; 3KCJvb8rTz@somemail.xyz
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * 3KCJvb8rTz@somemail.xyz; +72921388264; User-kRjI
     * </pre></blockquote>
     * etc.
     *
     * @param parseStr
     *        user input substring that contains contact props
     * @return new {@link Contact} instance (created via Spring context)
     *
     * @throws ParseException
     *         if contact props cannot be recognized
     */
    @Override
    public Contact parse(String parseStr) throws ParseException
    {
        var vals = parseStr.split(";");
        if (vals.length < 3)
            throw new ParseException("Expected number of properties for a new contact - 3");

        var contact = context.getBean("newContact", Contact.class);

        for (var val : vals)
        {
            val = val.strip();

            if (val.isEmpty())
                throw new ParseException("Empty account property");

            if (isCorrectEmail(val) && contact.getEmail() == null)
            {
                contact.setEmail(val);
            }
            else if (isCorrectPhoneNumber(val) && contact.getPhoneNumber() == null)
            {
                contact.setPhoneNumber(val);
            }
            else if (contact.getFullName() == null)
            {
                contact.setFullName(val);
            }
        }

        if (!contact.isAllPropsFilledIn())
            throw new ParseException("Incorrect new contact props");

        return contact;
    }
}
