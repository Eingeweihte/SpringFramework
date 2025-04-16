package der.eingeweihte.contacts.repository;

import der.eingeweihte.contacts.dto.Contact;
import der.eingeweihte.contacts.exception.ContactsRepositoryException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.*;

/**
 * It is the simple in-memory {@link Repository}. It is used as default {@link ContactsRepository} implementation. <br>
 * This bean is eligible for registration only if profile 'in-memory' is active.
 *
 * @see Profile @Profile
 */
@Repository
@Profile("in-memory")
@Slf4j
public class InMemoryRepository implements ContactsRepository<Contact, UUID>
{
    private final Map<UUID, Contact> contacts = new HashMap<>();

    @Override
    public void addContact(Contact contact)
    {
        log.debug("addContact(Contact): contact={}", contact);

        contact.setId(UUID.randomUUID());
        contacts.put(contact.getId(), contact);
    }

    @Override
    public void addAllContacts(Collection<Contact> contacts)
    {
        log.debug("addAllContacts(Collection<Contact>): contacts={}", contacts);

        for (var contact : contacts)
            addContact(contact);
    }

    @Override
    public Optional<Contact> getContact(UUID id)
    {
        log.debug("getContact(UUID): id={}", id);
        return Optional.ofNullable(contacts.get(id));
    }

    @Override
    public List<Contact> getAllContacts()
    {
        log.debug("getAllContacts(): contacts={}", contacts);
        return contacts.values().stream().toList();
    }

    @Override
    public void updateContact(Contact contact)
    {
        log.debug("updateContact(Contact): contact={}", contact);
        contacts.put(contact.getId(), contact);
    }

    @Override
    public void deleteContact(UUID id) throws ContactsRepositoryException
    {
        log.debug("deleteContact(UUID): id={}", id);
        contacts.remove(id);
    }

    @Override
    public void deleteAllContacts()
    {
        log.debug("deleteAllContacts(): contacts={}", contacts);
        contacts.clear();
    }

    /**
     * It is fills in repository with default {@link Contact} list.
     */
    @PostConstruct
    void postConstruct()
    {
        log.debug("postConstruct(): Created default contacts");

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
