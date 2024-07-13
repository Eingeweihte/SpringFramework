package org.example.contacts;

import java.util.Collection;
import java.util.NoSuchElementException;

public interface ContactsService<T>
{
    Collection<T> getAllContacts();

    /**
     * @throws AlreadyExistsException
     *         if contact is already exist
     */
    void addContact(Contact contact) throws AlreadyExistsException;

    /**
     * @throws NoSuchElementException
     *         if contact specified by email is not exist
     * @throws IllegalArgumentException
     *         if email is incorrect
     */
    void removeContactByEmail(String email) throws NoSuchElementException, IllegalArgumentException;

    void saveAllContactsToFile();
}
