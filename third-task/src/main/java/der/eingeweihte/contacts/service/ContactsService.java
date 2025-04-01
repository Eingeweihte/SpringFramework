package der.eingeweihte.contacts.service;

import der.eingeweihte.contacts.exception.ContactsServiceException;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ContactsService<T, I>
{
    void addContact(T contact) throws ContactsServiceException;

    void addAllContacts(Collection<T> contacts) throws ContactsServiceException;

    Optional<T> getContactById(I id) throws ContactsServiceException;

    List<T> getContacts() throws ContactsServiceException;

    void updateContact(I id, T contact) throws ContactsServiceException;

    void deleteContact(I id) throws ContactsServiceException;
}
