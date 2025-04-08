package der.eingeweihte.contacts.controller;

import der.eingeweihte.contacts.dto.Contact;
import der.eingeweihte.contacts.exception.ContactsServiceException;
import der.eingeweihte.contacts.service.ContactsService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ContactsController
{
    private static final String REDIRECT_TO_INDEX = "redirect:/";

    private final ContactsService<Contact, UUID> contactsService;

    @GetMapping("/")
    public String index(Model model, HttpServletRequest request)
    {
        logRequest(request);
        model.addAttribute("contacts", contactsService.getContacts());

        return "index";
    }

    @GetMapping("/contact/new")
    public String createContactForm(Model model, HttpServletRequest request)
    {
        logRequest(request);

        model.addAttribute("header", "New Contact")
            .addAttribute("action", "/contact/new")
            .addAttribute("contact", new Contact())
            .addAttribute("contacts", contactsService.getContacts());

        return "contact-attributes-form";
    }

    @PostMapping("/contact/new")
    public String createContact(@ModelAttribute Contact contact, HttpServletRequest request)
        throws ContactsServiceException
    {
        logRequest(request);
        contactsService.addContact(contact);

        return REDIRECT_TO_INDEX;
    }

    @GetMapping("/contact/edit/{id}")
    public String editContactForm(@PathVariable UUID id, Model model, HttpServletRequest request)
        throws NoResourceFoundException
    {
        logRequest(request);

        var contact = getContactIfExistsOrThrow(id, HttpMethod.GET);
        var header = String.format(
            "Edit contact '%s %s'",
            contact.getFirstname(), contact.getLastname()
        );

        model.addAttribute("header", header)
            .addAttribute("action", "/contact/edit/" + id)
            .addAttribute("contact", contact)
            .addAttribute("contacts", contactsService.getContacts());

        return "contact-attributes-form";
    }

    @PostMapping(value = "/contact/edit/{id}")
    public String editContact(@PathVariable UUID id, @ModelAttribute Contact contact, HttpServletRequest request)
        throws NoResourceFoundException
    {
        logRequest(request);

        getContactIfExistsOrThrow(id, HttpMethod.POST);
        contactsService.updateContact(id, contact);

        return REDIRECT_TO_INDEX;
    }

    @GetMapping(value = "/contact/delete/{id}")
    public String deleteContact(@PathVariable UUID id, HttpServletRequest request) throws NoResourceFoundException
    {
        logRequest(request);

        getContactIfExistsOrThrow(id, HttpMethod.GET);
        contactsService.deleteContact(id);

        return REDIRECT_TO_INDEX;
    }

    private Contact getContactIfExistsOrThrow(UUID id, HttpMethod method) throws NoResourceFoundException
    {
        log.debug("getContactIfExistsOrThrow(UUID, HttpMethod): id={}, method={})", id, method);

        var optContact = contactsService.getContactById(id);
        if (optContact.isEmpty())
            throw new NoResourceFoundException(method, "Contact with id " + id + " not found");

        return optContact.get();
    }

    private void logRequest(HttpServletRequest request)
    {
        log.debug(
            "{} request from [{}] to '{}' with attributes [{}]",
            request.getMethod(),
            request.getRemoteAddr(),
            request.getRequestURI(),
            request.getParameterMap()
                .entrySet()
                .stream()
                .map(
                    entry -> entry.getKey() + "=" + Arrays.toString(entry.getValue())
                )
                .collect(
                    Collectors.collectingAndThen(
                        Collectors.joining(", "),
                        result -> result.isEmpty() ? "< none >" : result
                    )
                )
        );
    }
}
