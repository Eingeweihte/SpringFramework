package der.eingeweihte.contacts.repository;

import der.eingeweihte.contacts.dto.Contact;
import der.eingeweihte.contacts.exception.ContactsRepositoryException;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class InMemoryRepository implements ContactsRepository<Contact, UUID>
{
    private final Map<UUID, Contact> contacts = new HashMap<>();

    @Override
    public void addContact(Contact contact)
    {
        contact.setId(UUID.randomUUID());
        contacts.put(contact.getId(), contact);
    }

    @Override
    public void addAllContacts(Collection<Contact> contacts)
    {
        for (var contact : contacts)
            addContact(contact);
    }

    @Override
    public Optional<Contact> getContact(UUID id)
    {
        return Optional.ofNullable(contacts.get(id));
    }

    @Override
    public List<Contact> getAllContacts()
    {
        return contacts.values().stream().toList();
    }

    @Override
    public void updateContact(Contact contact)
    {
        contacts.put(contact.getId(), contact);
    }

    @Override
    public void deleteContact(UUID id) throws ContactsRepositoryException
    {
        contacts.remove(id);
    }

    @Override
    public void deleteAllContacts()
    {
        contacts.clear();
    }

    @PostConstruct
    void postConstruct()
    {
        var list = List.of(
            new Contact(
                null,
                "Anna",
                "Petrova",
                "anna.petrova89@gmail.com",
                "+79264567890"
            ),
            new Contact(
                null,
                "Dmitry",
                "Sokolov",
                "d.sokolov@yandex.ru",
                "+79151234567"
            ),
            new Contact(
                null,
                "Ekaterina",
                "Vasileva",
                "kate.vasileva2001@mail.ru",
                "+79037890123"
            ),
            new Contact(
                null,
                "Alexey",
                "Morozov",
                "alex.morozoff34@gmail.com",
                "+79623456789"
            ),
            new Contact(
                null,
                "Maria",
                "Kuznetsova",
                "mary.kuznetsova92@bk.ru",
                "+79298765432"
            )
        );

        list.forEach(this::addContact);
    }
}
