package der.eingeweihte.contacts.service;

import der.eingeweihte.contacts.dto.Contact;
import der.eingeweihte.contacts.exception.ContactsServiceException;
import der.eingeweihte.contacts.repository.ContactsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class DefaultContactsService implements ContactsService<Contact, UUID>
{
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]+$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[.a-z0-9]+@[a-z0-9]+.[a-z]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{11}$");

    private final ContactsRepository<Contact, UUID> contactsRepository;

    @Override
    public void addContact(Contact contact) throws ContactsServiceException
    {
        validateContact(contact);
        contactsRepository.addContact(contact);
    }

    @Override
    public void addAllContacts(Collection<Contact> contacts) throws ContactsServiceException
    {
        contacts.forEach(this::validateContact);
        contactsRepository.addAllContacts(contacts);
    }

    @Override
    public Optional<Contact> getContactById(UUID id)
    {
        return contactsRepository.getContactById(id);
    }

    @Override
    public List<Contact> getContacts()
    {
        return contactsRepository.getContacts();
    }

    @Override
    public void updateContact(UUID id, Contact contact) throws ContactsServiceException
    {
        validateContact(contact);

        if (contactsRepository.getContactById(id).isEmpty())
        {
            addContact(contact);
        }
        else
        {
            contact.setId(id);
            contactsRepository.updateContact(contact);
        }
    }

    @Override
    public void deleteContact(UUID id)
    {
        contactsRepository.deleteContact(id);
    }

    private void validateContact(Contact contact) throws ContactsServiceException
    {
        var list = new ArrayList<String>();

        if (!NAME_PATTERN.matcher(contact.getFirstname()).matches())
            list.add("'firstname'");

        if (!NAME_PATTERN.matcher(contact.getLastname()).matches())
            list.add("'lastname'");

        if (!EMAIL_PATTERN.matcher(contact.getEmail()).matches())
            list.add("'email'");

        if (!PHONE_PATTERN.matcher(contact.getPhone()).matches())
            list.add("'phone'");

        String msg = String.format(
            "%s %s %s invalid",
            list.size() > 1 ? "Attributes:" : "Attribute",
            String.join(", ", list),
            list.size() > 1 ? "are" : "is"
        );

        if (!list.isEmpty())
            throw new ContactsServiceException(msg);
    }
}
