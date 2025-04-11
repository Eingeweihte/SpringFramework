package der.eingeweihte.contacts.repository;

import der.eingeweihte.contacts.exception.ContactsRepositoryException;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * It is a {@link Repository @Repository} type for an abstract contact type. Implementations implies managing data
 * storage.
 *
 * @param <T> A contact type.
 * @param <I> A contact ID type. ID value must be unique.
 */
public interface ContactsRepository<T, I>
{
    /**
     * Adds a new {@link T} contact to data storage.
     *
     * @param contact a {@link T} contact instance.
     *
     * @throws ContactsRepositoryException if something was wrong.
     */
    void addContact(T contact) throws ContactsRepositoryException;

    /**
     * Adds several new {@link T} contacts to data storage.
     *
     * @param contacts {@link Collection} of {@link T} contacts.
     *
     * @throws ContactsRepositoryException if something was wrong.
     *
     * @implSpec This method conceived for batch insertion and does not assume to delegating calls to
     *           {@link #addContact(Object)}.
     */
    void addAllContacts(Collection<T> contacts) throws ContactsRepositoryException;

    /**
     * Retrieves a {@link T} contact instance by related {@link I} ID.
     *
     * @param id an {@link I} ID instance.
     *
     * @return {@code Optional.ofNullable(T)}.
     *
     * @throws ContactsRepositoryException if something was wrong.
     *
     * @see Optional#ofNullable(Object)
     */
    Optional<T> getContact(I id) throws ContactsRepositoryException;

    /**
     * Retrieves {@link List} of all {@link T} contacts.
     *
     * @return {@code List<T>}, which contains full contact list.
     *
     * @throws ContactsRepositoryException if something was wrong.
     */
    List<T> getAllContacts() throws ContactsRepositoryException;

    /**
     * Updates a {@link T} contact instance. Related {@link I} ID must be set into {@link T} contact instance.
     *
     * @param contact a {@link T} contact instance, which contains new data properties and {@link I} ID of existed
     *                instance.
     *
     * @throws ContactsRepositoryException if something was wrong.
     */
    void updateContact(T contact) throws ContactsRepositoryException;

    /**
     * Deletes a {@link T} contact instance by related {@link I} ID.
     *
     * @param id an {@link I} ID instance.
     *
     * @throws ContactsRepositoryException if something was wrong.
     */
    void deleteContact(I id) throws ContactsRepositoryException;

    /**
     * Deletes all {@link T} contact instances.
     *
     * @throws ContactsRepositoryException if something was wrong.
     *
     * @implSpec This method conceived for batch deleting and does not assume to delegating calls to
     *           {@link #deleteContact(Object)}.
     */
    void deleteAllContacts() throws ContactsRepositoryException;
}
