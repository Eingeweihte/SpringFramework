package der.eingeweihte.contacts.service;

import der.eingeweihte.contacts.exception.ContactsServiceException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * It is a {@link Service @Service} type for an abstract contact type. Implementations implies for managing business
 * logic.
 *
 * @param <T> A contact type.
 * @param <I> A contact ID type. It's values must be unique.
 */
public interface ContactsService<T, I>
{
    /**
     * Handles to addition a new {@link T} contact instance to list on service layer.
     *
     * @param contact a {@link T} contact instance.
     *
     * @throws ContactsServiceException if something was wrong.
     */
    void addContact(T contact) throws ContactsServiceException;

    /**
     * Handles to addition several new {@link T} contact instances to list on service layer.
     *
     * @param contacts {@link Collection} of {@link T} contacts.
     *
     * @throws ContactsServiceException if something was wrong.
     *
     * @implSpec This method is conceived for batch handle and does not assume to delegating calls to
     *           {@link #addContact(Object)}.
     */
    void addAllContacts(Collection<T> contacts) throws ContactsServiceException;

    /**
     * Handles to retrieving a {@link T} contact instance by related {@link I} ID from list on service layer.
     *
     * @param id an {@link I} ID instance.
     *
     * @return {@code Optional.ofNullable(T)}.
     *
     * @throws ContactsServiceException if something was wrong.
     *
     * @see Optional#ofNullable(Object)
     */
    Optional<T> getContactById(I id) throws ContactsServiceException;

    /**
     * Handles to retrieving full list of {@link T} contact instances on service layer.
     *
     * @return {@code List<T>}, which contains full contact list.
     *
     * @throws ContactsServiceException if something was wrong.
     */
    List<T> getContacts() throws ContactsServiceException;

    /**
     * Handles to updating a {@link T} contact instance by related {@link I} ID on service layer.
     *
     * @param id      an {@link I} ID instance.
     * @param contact a {@link T} contact instance.
     *
     * @throws ContactsServiceException if something was wrong.
     */
    void updateContact(I id, T contact) throws ContactsServiceException;

    /**
     * Handles to deleting a {@link T} contact instance by related {@link I} ID on service layer.
     *
     * @param id an {@link I} ID instance.
     *
     * @throws ContactsServiceException if something was wrong.
     */
    void deleteContact(I id) throws ContactsServiceException;
}
