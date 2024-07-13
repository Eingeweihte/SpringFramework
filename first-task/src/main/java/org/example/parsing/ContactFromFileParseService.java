package org.example.parsing;

import org.example.contacts.Contact;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

@Service
public class ContactFromFileParseService extends AbstractContactParseService<List<String>, HashSet<Contact>>
{
    private static final Logger log = LoggerFactory.getLogger(ContactFromFileParseService.class);

    private final ApplicationContext context;

    @Autowired
    public ContactFromFileParseService(ApplicationContext context)
    {
        this.context = context;
    }

    /**
     * It is assumed that contacts-file format is:
     * <blockquote><pre>
     * ...
     * <name>;<phone_number>;<email_address>
     * ...
     * </pre></blockquote>
     * where {@code <name>} is non-blank,
     * {@code  <phone_number>} and {@code <email_address>} are correct
     *
     * @param lines
     *        lines from file
     * @return {@link HashSet} that contains {@link Contact} instances (that created via Spring context)
     */
    @Override
    public HashSet<Contact> parse(List<String> lines)
    {
        var contactsSet = new HashSet<Contact>();

        for (var line : lines)
        {
            var props = line.split(";");

            if (props.length != 3)
            {
                log.warn("Wrong number of props in line: [{}]. Line will be skipped", line);
                continue;
            }

            if (props[0].isBlank())
            {
                log.warn("Blank contact name in line: [{}]. Line will be skipped", line);
                continue;
            }

            if (!isCorrectPhoneNumber(props[1]))
            {
                log.warn("Invalid phone number in line: [{}]. Line will be skipped", line);
                continue;
            }

            if (!isCorrectEmail(props[2]))
            {
                log.warn("Invalid email address in line: [{}]. Line will be skipped", line);
                continue;
            }

            var contact = (Contact) context.getBean("newContactByAllProps", (Object[]) props);
            contactsSet.add(contact);
        }

        return contactsSet;
    }
}
