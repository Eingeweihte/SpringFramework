package der.eingeweihte.contacts.repository;

import der.eingeweihte.contacts.dto.Contact;
import der.eingeweihte.contacts.exception.ContactsRepositoryException;
import der.eingeweihte.contacts.repository.mapper.ContactRowMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * This is the {@link Repository @Repository}, which is intended for working with a certain DBMS. In particular Postgres
 * and H2. <br>
 * This bean is eligible for registration only if profile 'in-memory' is <u>not</u> active.
 *
 * @see Profile @Profile
 */
@Repository
@Profile("!in-memory")
@RequiredArgsConstructor
@Slf4j
public class DBMSContactsRepository implements ContactsRepository<Contact, UUID>
{
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void addContact(Contact contact) throws ContactsRepositoryException
    {
        log.debug("addContact(Contact): contact={}", contact);

        String query = "INSERT INTO contacts (firstname, lastname, email, phone) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(
            query,
            contact.getFirstname(),
            contact.getLastname(),
            contact.getEmail(),
            contact.getPhone()
        );
    }

    @Override
    public void addAllContacts(Collection<Contact> contacts) throws ContactsRepositoryException
    {
        log.debug("addAllContacts(Collection<Contact>): contacts={}", contacts);

        String query = "INSERT INTO contacts (firstname, lastname, email, phone) VALUES (?, ?, ?, ?)";
        jdbcTemplate.batchUpdate(
            query,
            contacts,
            contacts.size(),
            (prepStatement, contact) -> {
                prepStatement.setString(1, contact.getFirstname());
                prepStatement.setString(2, contact.getLastname());
                prepStatement.setString(3, contact.getEmail());
                prepStatement.setString(4, contact.getPhone());
            }
        );
    }

    @Override
    public Optional<Contact> getContact(UUID id) throws ContactsRepositoryException
    {
        log.debug("getContact(UUID): id={}", id);

        String query = "SELECT * FROM contacts WHERE id = ?";
        var contact = DataAccessUtils.singleResult(
            jdbcTemplate.query(
                query,
                new ArgumentPreparedStatementSetter(new Object[] { id }),
                new RowMapperResultSetExtractor<>(new ContactRowMapper(), 1)
            )
        );

        return Optional.ofNullable(contact);
    }

    @Override
    public List<Contact> getAllContacts() throws ContactsRepositoryException
    {
        log.debug("getAllContacts()");

        String query = "SELECT * FROM contacts";
        return jdbcTemplate.query(query, new ContactRowMapper());
    }

    @Override
    public void updateContact(Contact contact) throws ContactsRepositoryException
    {
        log.debug("updateContact(Contact): contact={}", contact);

        var optContact = getContact(contact.getId());
        if (optContact.isEmpty())
            throw new ContactsRepositoryException(
                String.format("Contact with id '%s' not found", contact.getId())
            );

        String query = "UPDATE contacts SET firstname = ?, lastname = ?, email = ?, phone = ? WHERE id = ?";
        jdbcTemplate.update(
            query,
            contact.getFirstname(),
            contact.getLastname(),
            contact.getEmail(),
            contact.getPhone(),
            contact.getId()
        );
    }

    @Override
    public void deleteContact(UUID id) throws ContactsRepositoryException
    {
        log.debug("deleteContact(UUID): id={}", id);

        String query = "DELETE FROM contacts WHERE id = ?";
        jdbcTemplate.update(query, id);
    }

    @Override
    public void deleteAllContacts() throws ContactsRepositoryException
    {
        log.debug("deleteAllContacts()");

        String query = "DELETE FROM contacts";
        jdbcTemplate.update(query);
    }
}
