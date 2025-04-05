package der.eingeweihte.contacts.repository;

import der.eingeweihte.contacts.exception.ContactsRepositoryException;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ContactsRepository<T, I>
{
    void addContact(T contact) throws ContactsRepositoryException;

    void addAllContacts(Collection<T> contacts) throws ContactsRepositoryException;

    Optional<T> getContact(I id) throws ContactsRepositoryException;

    List<T> getAllContacts() throws ContactsRepositoryException;

    void updateContact(T contact) throws ContactsRepositoryException;

    void deleteContact(I id) throws ContactsRepositoryException;

    void deleteAllContacts() throws ContactsRepositoryException;
}
