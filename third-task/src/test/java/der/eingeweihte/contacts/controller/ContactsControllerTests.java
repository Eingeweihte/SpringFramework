package der.eingeweihte.contacts.controller;

import der.eingeweihte.contacts.dto.Contact;
import der.eingeweihte.contacts.repository.ContactsRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;
import java.util.UUID;

import static org.springframework.http.HttpStatus.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("ContactsController tests")
class ContactsControllerTests
{
    private static final String TEST_CONTACT_FIRSTNAME = "John";
    private static final String TEST_CONTACT_LASTNAME = "Doe";
    private static final String TEST_CONTACT_EMAIL = "mail@example.com";
    private static final String TEST_CONTACT_PHONE = "+79876543219";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContactsRepository<Contact, UUID> contactsRepository;

    @BeforeEach
    void beforeEach()
    {
        contactsRepository.deleteAllContacts();
    }

    @Nested
    @Order(1)
    @DisplayName("Index tests")
    class IndexTests
    {
        @Test
        @DisplayName("GET Request to '/'")
        void whenPerformGetRequestToEndpoint_thenReturnsCorrectModelAndView() throws Exception
        {
            mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("contacts"));
        }
    }

    @Nested
    @Order(2)
    @DisplayName("Non-existent resources tests")
    class NonExistentResourcesTests
    {
        @Test
        @DisplayName("GET Request to '/non-existent'")
        void whenPerformGetRequestToNonExistentEndpoint_thenReturnsNotFoundErrorPage() throws Exception
        {
            mockMvc.perform(get("/non-existent"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", NOT_FOUND.value()))
                .andExpect(model().attribute("error", NOT_FOUND.getReasonPhrase()))
                .andExpect(model().attributeExists("timestamp"))
                .andExpect(model().attribute("path", "/non-existent"))
                .andExpect(model().attributeExists("message"))
                .andExpect(model().attributeDoesNotExist("cause"))
                .andExpect(model().attributeExists("trace"));
        }
    }

    @Nested
    @Order(3)
    @DisplayName("New contact tests")
    class NewContactTests
    {
        @Nested
        @Order(1)
        @DisplayName("New contact form tests")
        class NewContactFormTests
        {
            @Test
            @DisplayName("GET Request to '/contact/new'")
            void whenPerformGetRequestToEndpoint_thenReturnsCorrectModelAndView() throws Exception
            {
                mockMvc.perform(get("/contact/new"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("contact-attributes-form"))
                    .andExpect(model().attributeExists("header"))
                    .andExpect(model().attribute("action", "/contact/new"))
                    .andExpect(model().attributeExists("contact"))
                    .andExpect(model().attributeExists("contacts"));
            }
        }

        @Nested
        @Order(2)
        @DisplayName("Create new contact tests")
        class CreateNewContactTests
        {
            @Test
            @DisplayName("POST Request to '/contact/new' (with valid params)")
            void whenPerformPostRequestWithValidParamsToEndpoint_thenCreatesNewContactAndRedirectsToIndex()
                throws Exception
            {
                assertThat(testContactIsPresent()).isFalse();

                mockMvc.perform(
                        post("/contact/new")
                            .param("firstname", TEST_CONTACT_FIRSTNAME)
                            .param("lastname", TEST_CONTACT_LASTNAME)
                            .param("email", TEST_CONTACT_EMAIL)
                            .param("phone", TEST_CONTACT_PHONE)
                    )
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/"));

                assertThat(testContactIsPresent()).isTrue();
            }

            private boolean testContactIsPresent()
            {
                return contactsRepository.getAllContacts()
                           .stream()
                           .anyMatch(
                               elem -> elem.getFirstname().equals(TEST_CONTACT_FIRSTNAME)
                                           && elem.getLastname().equals(TEST_CONTACT_LASTNAME)
                                           && elem.getEmail().equals(TEST_CONTACT_EMAIL)
                                           && elem.getPhone().equals(TEST_CONTACT_PHONE)
                           );
            }

            @Test
            @DisplayName("POST Request to '/contact/new' (with invalid params)")
            void whenPerformPostRequestWithInvalidParamsToEndpoint_thenCreatesNewContactAndRedirectsToIndex()
                throws Exception
            {
                mockMvc.perform(
                        post("/contact/new")
                            .param("firstname", "!John")
                            .param("lastname", "!Doe")
                            .param("email", "mail#example.com")
                            .param("phone", "911")
                    )
                    .andExpect(status().isBadRequest())
                    .andExpect(view().name("error"))
                    .andExpect(model().attribute("status", BAD_REQUEST.value()))
                    .andExpect(model().attribute("error", BAD_REQUEST.getReasonPhrase()))
                    .andExpect(model().attributeExists("timestamp"))
                    .andExpect(model().attribute("path", "/contact/new"))
                    .andExpect(model().attributeExists("message"))
                    .andExpect(model().attributeExists("trace"));
            }
        }
    }

    @Nested
    @Order(4)
    @DisplayName("Edit contact tests")
    class EditContactTests
    {
        @Nested
        @Order(1)
        @DisplayName("Edit contact form tests")
        class EditContactFormTests
        {
            @Test
            @DisplayName("GET Request to '/contact/edit/{id}' (valid UUID)")
            void whenPerformGetRequestToEndpointWithValidUUID_thenReturnsCorrectModelAndView() throws Exception
            {
                var contact = new Contact(
                    null,
                    TEST_CONTACT_FIRSTNAME,
                    TEST_CONTACT_LASTNAME,
                    TEST_CONTACT_EMAIL,
                    TEST_CONTACT_PHONE
                );
                contactsRepository.addContact(contact);

                var url = "/contact/edit/" + getValidTestContactId();
                mockMvc.perform(get(url))
                    .andExpect(status().isOk())
                    .andExpect(view().name("contact-attributes-form"))
                    .andExpect(model().attributeExists("header"))
                    .andExpect(model().attribute("action", url))
                    .andExpect(model().attributeExists("contact"))
                    .andExpect(model().attributeExists("contacts"));
            }

            @Test
            @DisplayName("GET Request to '/contact/edit/{id}' (invalid UUID)")
            void whenPerformGetRequestToEndpointWithInvalidUUID_thenReturnsNotFoundErrorPage() throws Exception
            {
                mockMvc.perform(get("/contact/edit/not-a-uuid"))
                    .andExpect(status().isNotFound())
                    .andExpect(view().name("error"))
                    .andExpect(model().attribute("status", NOT_FOUND.value()))
                    .andExpect(model().attribute("error", NOT_FOUND.getReasonPhrase()))
                    .andExpect(model().attributeExists("timestamp"))
                    .andExpect(model().attribute("path", "/contact/edit/not-a-uuid"))
                    .andExpect(model().attributeExists("message"))
                    .andExpect(model().attributeDoesNotExist("cause"))
                    .andExpect(model().attributeExists("trace"));
            }

            @Test
            @DisplayName("GET Request to '/contact/edit/{id}' (valid non-existent UUID)")
            void whenPerformGetRequestToEndpointWithValidNonExistentUUID_thenReturnsNotFoundErrorPage() throws Exception
            {
                var url = "/contact/edit/" + UUID.randomUUID();

                mockMvc.perform(get(url))
                    .andExpect(status().isNotFound())
                    .andExpect(view().name("error"))
                    .andExpect(model().attribute("status", NOT_FOUND.value()))
                    .andExpect(model().attribute("error", NOT_FOUND.getReasonPhrase()))
                    .andExpect(model().attributeExists("timestamp"))
                    .andExpect(model().attribute("path", url))
                    .andExpect(model().attributeExists("message"))
                    .andExpect(model().attributeDoesNotExist("cause"))
                    .andExpect(model().attributeExists("trace"));
            }
        }

        @Nested
        @Order(2)
        @DisplayName("Edit contact data tests")
        class EditContactDataTests
        {
            @Test
            @DisplayName("POST Request to '/contact/edit/{id}' (valid UUID)")
            void whenPerformPostRequestToEndpointWithValidUUID_thenReturnsCorrectModelAndView() throws Exception
            {
                var contact = new Contact(
                    null,
                    TEST_CONTACT_FIRSTNAME,
                    TEST_CONTACT_LASTNAME,
                    TEST_CONTACT_EMAIL,
                    TEST_CONTACT_PHONE
                );
                contactsRepository.addContact(contact);

                var validId = getValidTestContactId();
                var url = "/contact/edit/" + validId;
                mockMvc.perform(
                        post(url)
                            .param("firstname", "Nebuchadnezzar")
                            .param("lastname", TEST_CONTACT_LASTNAME)
                            .param("email", TEST_CONTACT_EMAIL)
                            .param("phone", TEST_CONTACT_PHONE)
                    )
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/"));

                boolean isPresent = contactsRepository.getAllContacts()
                                        .stream()
                                        .anyMatch(
                                            elem -> elem.getId().toString().equals(validId)
                                                        && elem.getFirstname().equals("Nebuchadnezzar")
                                        );

                assertThat(isPresent).isTrue();
            }

            @Test
            @DisplayName("POST Request to '/contact/edit/{id}' (invalid UUID)")
            void whenPerformPostRequestToEndpointWithInvalidUUID_thenReturnsNotFoundErrorPage() throws Exception
            {
                mockMvc.perform(
                        post("/contact/edit/not-a-uuid")
                            .param("firstname", "Nebuchadnezzar")
                            .param("lastname", TEST_CONTACT_LASTNAME)
                            .param("email", TEST_CONTACT_EMAIL)
                            .param("phone", TEST_CONTACT_PHONE)
                    )
                    .andExpect(status().isNotFound())
                    .andExpect(view().name("error"))
                    .andExpect(model().attribute("status", NOT_FOUND.value()))
                    .andExpect(model().attribute("error", NOT_FOUND.getReasonPhrase()))
                    .andExpect(model().attributeExists("timestamp"))
                    .andExpect(model().attribute("path", "/contact/edit/not-a-uuid"))
                    .andExpect(model().attributeExists("message"))
                    .andExpect(model().attributeDoesNotExist("cause"))
                    .andExpect(model().attributeExists("trace"));
            }

            @Test
            @DisplayName("POST Request to '/contact/edit/{id}' (valid non-existent UUID)")
            void whenPerformPostRequestToEndpointWithValidNonExistentUUID_thenReturnsNotFoundErrorPage() throws Exception
            {
                var url = "/contact/edit/" + UUID.randomUUID();

                mockMvc.perform(
                        post(url)
                            .param("firstname", "Nebuchadnezzar")
                            .param("lastname", TEST_CONTACT_LASTNAME)
                            .param("email", TEST_CONTACT_EMAIL)
                            .param("phone", TEST_CONTACT_PHONE)
                    )
                    .andExpect(status().isNotFound())
                    .andExpect(view().name("error"))
                    .andExpect(model().attribute("status", NOT_FOUND.value()))
                    .andExpect(model().attribute("error", NOT_FOUND.getReasonPhrase()))
                    .andExpect(model().attributeExists("timestamp"))
                    .andExpect(model().attribute("path", url))
                    .andExpect(model().attributeExists("message"))
                    .andExpect(model().attributeDoesNotExist("cause"))
                    .andExpect(model().attributeExists("trace"));
            }
        }
    }

    @Nested
    @Order(5)
    @DisplayName("Delete contact tests")
    class DeleteContactTests
    {
        @Test
        @DisplayName("GET Request to '/contact/delete/{id}' (valid UUID)")
        void whenPerformGetRequestToEndpointWithValidUUID_thenReturnsCorrectModelAndView() throws Exception
        {
            var contact = new Contact(
                null,
                TEST_CONTACT_FIRSTNAME,
                TEST_CONTACT_LASTNAME,
                TEST_CONTACT_EMAIL,
                TEST_CONTACT_PHONE
            );
            contactsRepository.addContact(contact);

            assertThat(testContactIsPresent()).isTrue();

            var url = "/contact/delete/" + getValidTestContactId();
            mockMvc.perform(get(url))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

            assertThat(testContactIsPresent()).isFalse();
        }

        private boolean testContactIsPresent()
        {
            return contactsRepository.getAllContacts()
                       .stream()
                       .anyMatch(
                           elem -> elem.getFirstname().equals(TEST_CONTACT_FIRSTNAME)
                                       && elem.getLastname().equals(TEST_CONTACT_LASTNAME)
                                       && elem.getEmail().equals(TEST_CONTACT_EMAIL)
                                       && elem.getPhone().equals(TEST_CONTACT_PHONE)
                       );
        }

        @Test
        @DisplayName("GET Request to '/contact/delete/{id}' (invalid UUID)")
        void whenPerformGetRequestToEndpointWithInvalidUUID_thenReturnsNotFoundErrorPage() throws Exception
        {
            mockMvc.perform(get("/contact/delete/not-a-uuid"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", NOT_FOUND.value()))
                .andExpect(model().attribute("error", NOT_FOUND.getReasonPhrase()))
                .andExpect(model().attributeExists("timestamp"))
                .andExpect(model().attribute("path", "/contact/delete/not-a-uuid"))
                .andExpect(model().attributeExists("message"))
                .andExpect(model().attributeDoesNotExist("cause"))
                .andExpect(model().attributeExists("trace"));
        }

        @Test
        @DisplayName("GET Request to '/contact/delete/{id}' (valid non-existent UUID)")
        void whenPerformGetRequestToEndpointWithValidNonExistentUUID_thenReturnsNotFoundErrorPage() throws Exception
        {
            var url = "/contact/delete/" + UUID.randomUUID();

            mockMvc.perform(get(url))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", NOT_FOUND.value()))
                .andExpect(model().attribute("error", NOT_FOUND.getReasonPhrase()))
                .andExpect(model().attributeExists("timestamp"))
                .andExpect(model().attribute("path", url))
                .andExpect(model().attributeExists("message"))
                .andExpect(model().attributeDoesNotExist("cause"))
                .andExpect(model().attributeExists("trace"));
        }
    }

    private String getValidTestContactId() throws NoSuchElementException
    {
        return contactsRepository.getAllContacts()
                   .stream()
                   .filter(
                       elem -> elem.getFirstname().equals(TEST_CONTACT_FIRSTNAME)
                                   && elem.getLastname().equals(TEST_CONTACT_LASTNAME)
                                   && elem.getEmail().equals(TEST_CONTACT_EMAIL)
                                   && elem.getPhone().equals(TEST_CONTACT_PHONE)
                   )
                   .findAny()
                   .orElseThrow(NoSuchElementException::new)
                   .getId()
                   .toString();
    }
}
