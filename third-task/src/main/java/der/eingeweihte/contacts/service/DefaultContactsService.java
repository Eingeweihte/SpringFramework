package der.eingeweihte.contacts.service;

import der.eingeweihte.contacts.dto.Contact;
import der.eingeweihte.contacts.exception.ContactsServiceException;
import der.eingeweihte.contacts.repository.ContactsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

/**
 * It is the {@link Service @Service}, which used as default {@link ContactsService} implementation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DefaultContactsService implements ContactsService<Contact, UUID>
{
    /**
     * Both of names must contain at least one letter. Acceptable characters: {@code a-z}, {@code A-Z}, {@code 0-9},
     * {@code _}, {@code -}. Length conditionally not limited.
     *
     * <h6>Examples:</h6>
     * <ul>
     *   <li>{@code Anna}</li>
     *   <li>{@code Dmitry-4}</li>
     *   <li>{@code Alexey-2_old}</li>
     *   <li>{@code -}</li>
     * </ul>
     */
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\w-]+$");

    /**
     * An email address consists of several domain parts. These domain parts accept to use {@code a-z}, {@code 0-9} and
     * {@code -} characters, and separated via dot ({@code .}) one. The email address must contain at least by one
     * domain part on the left and on the right beside the {@code @} symbol, then finish with top-level domain
     * (according to these terms - another domain part). The number of subdomain parts or address length is not
     * conditionally limited.
     *
     * <h6>Examples:</h6>
     * <ul>
     *   <li>{@code sokolov@examplemail.org}</li>
     *   <li>{@code alex.morozoff34@examplemail.com}</li>
     *   <li>{@code a.b-4.c2.d.e@mail4life.f.g.h-9.xyz-aaa}</li>
     * </ul>
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-z0-9]+([.\\-][a-z0-9]+)*+@[a-z0-9]+([.\\-][a-z0-9]+)*+$"
    );

    /**
     * A phone number must contain 11 digits and optional plus ({@code +}) character at the start position.
     *
     * <h6>Examples:</h6>
     * <ul>
     *   <li>{@code +79623456789}</li>
     *   <li>{@code 89298765432}</li>
     * </ul>
     */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?\\d{11}$");

    private final ContactsRepository<Contact, UUID> contactsRepository;

    /**
     * Performs {@link Contact}'s property validation on related pattern compliance, then delegates call to
     * {@link ContactsRepository}.
     *
     * @param contact a new {@link Contact} instance.
     *
     * @throws ContactsServiceException if at least one {@link Contact}'s property doesn't comply with the related
     *                                  pattern.
     *
     * @see ContactsRepository#addContact(Object)
     * @see #validateContact(Contact)
     */
    @Override
    public void addContact(Contact contact) throws ContactsServiceException
    {
        log.debug("addContact(Contact): contact={}", contact);

        validateContact(contact);
        contactsRepository.addContact(contact);
    }

    /**
     * Performs each {@link Contact}'s property validation on related pattern compliance, then delegates call to
     * {@link ContactsRepository}.
     *
     * @param contacts {@link Collection} of {@link Contact}s.
     *
     * @throws ContactsServiceException if at least one {@link Contact}'s property doesn't comply with the related
     *                                  pattern.
     *
     * @see ContactsRepository#addAllContacts(Collection)
     * @see #validateContact(Contact)
     */
    @Override
    public void addAllContacts(Collection<Contact> contacts) throws ContactsServiceException
    {
        log.info("addAllContacts(Collection<Contact>): contacts={}", contacts);

        contacts.forEach(this::validateContact);
        contactsRepository.addAllContacts(contacts);
    }

    /**
     * Just delegates call to {@link ContactsRepository}.
     *
     * @param id an {@link UUID} instance.
     *
     * @return {@code Optional.ofNullable(Contact)}.
     *
     * @see ContactsRepository#getContact(Object)
     * @see Optional#ofNullable(Object)
     * @see Contact
     */
    @Override
    public Optional<Contact> getContactById(UUID id)
    {
        log.debug("getContactById(UUID): id={}", id);
        return contactsRepository.getContact(id);
    }

    /**
     * Just delegates call to {@link ContactsRepository}.
     *
     * @return {@code List<Contact>}, which contains full contact list.
     *
     * @see ContactsRepository#getAllContacts()
     * @see List
     * @see Contact
     */
    @Override
    public List<Contact> getContacts()
    {
        log.debug("getContacts()");
        return contactsRepository.getAllContacts();
    }

    /**
     * Performs {@link Contact}'s property validation on related pattern compliance, then delegates call to
     * {@link ContactsRepository}.
     *
     * @param id      an {@link UUID} instance.
     * @param contact a {@link Contact} instance.
     *
     * @throws ContactsServiceException if at least one {@link Contact}'s property doesn't comply with the related
     *                                  pattern.
     *
     * @see ContactsRepository#updateContact(Object)
     * @see #validateContact(Contact)
     */
    @Override
    public void updateContact(UUID id, Contact contact) throws ContactsServiceException
    {
        log.debug("updateContact(UUID, Contact): id={}, contact={}", id, contact);

        validateContact(contact);
        contactsRepository.updateContact(contact);
    }

    /**
     * Just delegates call to {@link ContactsRepository}.
     *
     * @param id an {@link UUID} instance.
     *
     * @see ContactsRepository#deleteContact(Object)
     */
    @Override
    public void deleteContact(UUID id)
    {
        log.debug("deleteContact(UUID): id={}", id);
        contactsRepository.deleteContact(id);
    }

    /**
     * It is the contact properties validator. Each property validated with related pattern.
     *
     * @param contact an {@link  Contact} instance.
     *
     * @throws ContactsServiceException if at least one {@link Contact}'s property doesn't comply with the related
     *                                  pattern. A list of incorrect properties is included in the exception message.
     *
     * @see #NAME_PATTERN
     * @see #EMAIL_PATTERN
     * @see #PHONE_PATTERN
     */
    private void validateContact(Contact contact) throws ContactsServiceException
    {
        log.debug("validateContact(Contact): contact={}", contact);

        var list = new ArrayList<String>();

        if (!NAME_PATTERN.matcher(contact.getFirstname()).matches())
            list.add("'firstname'");

        if (!NAME_PATTERN.matcher(contact.getLastname()).matches())
            list.add("'lastname'");

        if (!EMAIL_PATTERN.matcher(contact.getEmail()).matches())
            list.add("'email'");

        if (!PHONE_PATTERN.matcher(contact.getPhone()).matches())
            list.add("'phone'");

        if (!list.isEmpty())
        {
            throw new ContactsServiceException(
                String.format(
                    "%s %s %s invalid",
                    list.size() > 1 ? "Attributes:" : "Attribute",
                    String.join(", ", list),
                    list.size() > 1 ? "are" : "is"
                )
            );
        }
    }
}
