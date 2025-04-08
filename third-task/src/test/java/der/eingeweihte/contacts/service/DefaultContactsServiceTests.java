package der.eingeweihte.contacts.service;

import der.eingeweihte.contacts.dto.Contact;
import der.eingeweihte.contacts.exception.ContactsServiceException;
import der.eingeweihte.contacts.repository.ContactsRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultContactsService tests")
class DefaultContactsServiceTests
{
    private static final String TEST_CONTACT_FIRSTNAME = "John";
    private static final String TEST_CONTACT_LASTNAME = "Doe";
    private static final String TEST_CONTACT_EMAIL = "mail@example.com";
    private static final String TEST_CONTACT_PHONE = "+79876543219";

    @Mock
    private ContactsRepository<Contact, UUID> repositoryMock;

    private DefaultContactsService defaultContactsService;

    @BeforeEach
    void beforeEach()
    {
        defaultContactsService = new DefaultContactsService(repositoryMock);
    }

    @Nested
    @Order(1)
    @DisplayName("Add contact tests")
    class AddContactTests
    {
        @Test
        @DisplayName("Add contact (correct props)")
        void givenNoContactsInDB_whenAddCorrectContact_thenContactCorrectlyAdds()
        {
            var contact = new Contact(
                null,
                TEST_CONTACT_FIRSTNAME,
                TEST_CONTACT_LASTNAME,
                TEST_CONTACT_EMAIL,
                TEST_CONTACT_PHONE
            );

            defaultContactsService.addContact(contact);

            verify(repositoryMock, times(1)).addContact(contact);
        }

        @Test
        @DisplayName("Add contact (incorrect firstname)")
        void givenNoContactsInDB_whenAddContactWithIncorrectFirstname_thenThrows()
        {
            var contact = new Contact(
                null,
                "!~*",
                TEST_CONTACT_LASTNAME,
                TEST_CONTACT_EMAIL,
                TEST_CONTACT_PHONE
            );

            assertThatThrownBy(() -> defaultContactsService.addContact(contact))
                .isInstanceOf(ContactsServiceException.class)
                .hasMessage("Attribute 'firstname' is invalid");

            verify(repositoryMock, times(0)).addContact(contact);
        }

        @Test
        @DisplayName("Add contact (incorrect lastname)")
        void givenNoContactsInDB_whenAddContactWithIncorrectLastname_thenThrows()
        {
            var contact = new Contact(
                null,
                TEST_CONTACT_FIRSTNAME,
                "!~*",
                TEST_CONTACT_EMAIL,
                TEST_CONTACT_PHONE
            );

            assertThatThrownBy(() -> defaultContactsService.addContact(contact))
                .isInstanceOf(ContactsServiceException.class)
                .hasMessage("Attribute 'lastname' is invalid");

            verify(repositoryMock, times(0)).addContact(contact);
        }

        @Test
        @DisplayName("Add contact (incorrect email)")
        void givenNoContactsInDB_whenAddContactWithIncorrectEmail_thenThrows()
        {
            var contact = new Contact(
                null,
                TEST_CONTACT_FIRSTNAME,
                TEST_CONTACT_LASTNAME,
                "a#b.c",
                TEST_CONTACT_PHONE
            );

            assertThatThrownBy(() -> defaultContactsService.addContact(contact))
                .isInstanceOf(ContactsServiceException.class)
                .hasMessage("Attribute 'email' is invalid");

            verify(repositoryMock, times(0)).addContact(contact);
        }

        @Test
        @DisplayName("Add contact (incorrect phone)")
        void givenNoContactsInDB_whenAddContactWithIncorrectPhone_thenThrows()
        {
            var contact = new Contact(
                null,
                TEST_CONTACT_FIRSTNAME,
                TEST_CONTACT_LASTNAME,
                TEST_CONTACT_EMAIL,
                "911"
            );

            assertThatThrownBy(() -> defaultContactsService.addContact(contact))
                .isInstanceOf(ContactsServiceException.class)
                .hasMessage("Attribute 'phone' is invalid");

            verify(repositoryMock, times(0)).addContact(contact);
        }

        @Test
        @DisplayName("Add contact (incorrect firstname, email, phone)")
        void givenNoContactsInDB_whenAddContactWithIncorrectSeveralProps_thenThrows()
        {
            var contact = new Contact(
                null,
                "!~*",
                TEST_CONTACT_LASTNAME,
                "a#b.c",
                "911"
            );

            assertThatThrownBy(() -> defaultContactsService.addContact(contact))
                .isInstanceOf(ContactsServiceException.class)
                .hasMessage("Attributes: 'firstname', 'email', 'phone' are invalid");

            verify(repositoryMock, times(0)).addContact(contact);
        }

        @Test
        @DisplayName("Add contacts collection (correct props)")
        void givenNoContactsInDB_whenAddCorrectContactsCollection_thenContactsCorrectlyAdds()
        {
            var contactCollection = Stream.generate(() -> new Contact(
                    null,
                    TEST_CONTACT_FIRSTNAME,
                    TEST_CONTACT_LASTNAME,
                    TEST_CONTACT_EMAIL,
                    TEST_CONTACT_PHONE
                ))
                .limit(10)
                .toList();

            defaultContactsService.addAllContacts(contactCollection);

            verify(repositoryMock, times(1)).addAllContacts(contactCollection);
        }

        @Test
        @DisplayName("Add contacts collection (incorrect props)")
        void givenNoContactsInDB_whenAddContactsCollectionWithIncorrectProps_thenThrowsAndNoOneAdds()
        {
            var contactCollection = Stream.generate(() -> new Contact(
                    null,
                    "!~*",
                    TEST_CONTACT_LASTNAME,
                    "a#b.c",
                    TEST_CONTACT_PHONE
                ))
                .limit(10)
                .toList();

            assertThatThrownBy(() -> defaultContactsService.addAllContacts(contactCollection))
                .isInstanceOf(ContactsServiceException.class)
                .hasMessage("Attributes: 'firstname', 'email' are invalid");

            verify(repositoryMock, times(0)).addAllContacts(contactCollection);
        }
    }

    @Nested
    @Order(2)
    @DisplayName("Get contact tests")
    class GetContactTests
    {
        private static final UUID ID = UUID.fromString("b16d7979-e34a-409a-94fc-4fc6d7b9b9a8");

        @Test
        @DisplayName("Get contact (correct ID)")
        void givenContactInDB_whenGetContactByCorrectID_thenOptContactReturns()
        {
            var optContactFromRepo = Optional.of(
                new Contact(
                    ID,
                    TEST_CONTACT_FIRSTNAME,
                    TEST_CONTACT_LASTNAME,
                    TEST_CONTACT_EMAIL,
                    TEST_CONTACT_PHONE
                )
            );

            when(repositoryMock.getContact(ID))
                .thenReturn(optContactFromRepo);

            var optContactFromService = defaultContactsService.getContactById(ID);

            assertThat(optContactFromService).contains(optContactFromRepo.get());
            verify(repositoryMock, times(1)).getContact(ID);
        }

        @Test
        @DisplayName("Get contact (incorrect ID)")
        void givenContactInDB_whenGetContactByIncorrectID_thenOptEmptyReturns()
        {
            when(repositoryMock.getContact(ID))
                .thenReturn(Optional.empty());

            var optContactFromService = defaultContactsService.getContactById(ID);

            assertThat(optContactFromService).isEmpty();
            verify(repositoryMock, times(1)).getContact(ID);
        }
    }

    @Nested
    @Order(3)
    @DisplayName("Update contact tests")
    class UpdateContactTests
    {
        private static final UUID ID = UUID.fromString("b16d7979-e34a-409a-94fc-4fc6d7b9b9a8");

        @Test
        @DisplayName("Edit contact (correct props)")
        void givenNoContactsInDB_whenEditContactUsingCorrectProps_thenContactCorrectlyEdits()
        {
            var contact = new Contact(
                null,
                TEST_CONTACT_FIRSTNAME,
                TEST_CONTACT_LASTNAME,
                TEST_CONTACT_EMAIL,
                TEST_CONTACT_PHONE
            );

            defaultContactsService.updateContact(ID, contact);

            verify(repositoryMock, times(1)).updateContact(contact);
        }

        @Test
        @DisplayName("Edit contact (incorrect firstname)")
        void givenNoContactsInDB_whenEditContactUsingIncorrectFirstname_thenThrows()
        {
            var contact = new Contact(
                null,
                "!~*",
                TEST_CONTACT_LASTNAME,
                TEST_CONTACT_EMAIL,
                TEST_CONTACT_PHONE
            );

            assertThatThrownBy(() -> defaultContactsService.updateContact(ID, contact))
                .isInstanceOf(ContactsServiceException.class)
                .hasMessage("Attribute 'firstname' is invalid");

            verify(repositoryMock, times(0)).updateContact(contact);
        }

        @Test
        @DisplayName("Edit contact (incorrect lastname)")
        void givenNoContactsInDB_whenEditContactUsingIncorrectLastname_thenThrows()
        {
            var contact = new Contact(
                null,
                TEST_CONTACT_FIRSTNAME,
                "!~*",
                TEST_CONTACT_EMAIL,
                TEST_CONTACT_PHONE
            );

            assertThatThrownBy(() -> defaultContactsService.updateContact(ID, contact))
                .isInstanceOf(ContactsServiceException.class)
                .hasMessage("Attribute 'lastname' is invalid");

            verify(repositoryMock, times(0)).updateContact(contact);
        }

        @Test
        @DisplayName("Edit contact (incorrect email)")
        void givenNoContactsInDB_whenEditContactUsingIncorrectEmail_thenThrows()
        {
            var contact = new Contact(
                null,
                TEST_CONTACT_FIRSTNAME,
                TEST_CONTACT_LASTNAME,
                "a#b.c",
                TEST_CONTACT_PHONE
            );

            assertThatThrownBy(() -> defaultContactsService.updateContact(ID, contact))
                .isInstanceOf(ContactsServiceException.class)
                .hasMessage("Attribute 'email' is invalid");

            verify(repositoryMock, times(0)).updateContact(contact);
        }

        @Test
        @DisplayName("Edit contact (incorrect phone)")
        void givenNoContactsInDB_whenEditContactUsingIncorrectPhone_thenThrows()
        {
            var contact = new Contact(
                null,
                TEST_CONTACT_FIRSTNAME,
                TEST_CONTACT_LASTNAME,
                TEST_CONTACT_EMAIL,
                "911"
            );

            assertThatThrownBy(() -> defaultContactsService.updateContact(ID, contact))
                .isInstanceOf(ContactsServiceException.class)
                .hasMessage("Attribute 'phone' is invalid");

            verify(repositoryMock, times(0)).updateContact(contact);
        }

        @Test
        @DisplayName("Edit contact (incorrect firstname, email, phone)")
        void givenNoContactsInDB_whenEditContactWithIncorrectSeveralProps_thenThrows()
        {
            var contact = new Contact(
                null,
                "!~*",
                TEST_CONTACT_LASTNAME,
                "a#b.c",
                "911"
            );

            assertThatThrownBy(() -> defaultContactsService.addContact(contact))
                .isInstanceOf(ContactsServiceException.class)
                .hasMessage("Attributes: 'firstname', 'email', 'phone' are invalid");

            verify(repositoryMock, times(0)).updateContact(contact);
        }
    }

    @Nested
    @Order(4)
    @DisplayName("Delete contact tests")
    class DeleteContactTests
    {
        @Test
        @DisplayName("Delete contact (correct ID)")
        void givenContactInDB_whenDeleteContactByCorrectID_thenContactCorrectlyDeletes()
        {
            var id = UUID.fromString("b16d7979-e34a-409a-94fc-4fc6d7b9b9a8");
            defaultContactsService.deleteContact(id);

            verify(repositoryMock, times(1)).deleteContact(id);
        }
    }
}
