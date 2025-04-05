package der.eingeweihte.contacts.controller;

import der.eingeweihte.contacts.dto.Contact;
import der.eingeweihte.contacts.exception.ContactsServiceException;
import der.eingeweihte.contacts.service.ContactsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ContactsController
{
    private static final String REDIRECT_TO_INDEX = "redirect:/";

    private final ContactsService<Contact, UUID> contactsService;

    @GetMapping("/")
    public String index(Model model)
    {
        model.addAttribute("contacts", contactsService.getContacts());

        return "index";
    }

    @GetMapping("/contact/new")
    public String createContactForm(Model model)
    {
        model.addAttribute("header", "New Contact")
            .addAttribute("action", "/contact/new")
            .addAttribute("contact", new Contact())
            .addAttribute("contacts", contactsService.getContacts());

        return "contact-attributes-form";
    }

    @PostMapping("/contact/new")
    public String createContact(@ModelAttribute Contact contact) throws ContactsServiceException
    {
        contactsService.addContact(contact);

        return REDIRECT_TO_INDEX;
    }

    @GetMapping("/contact/edit/{id}")
    public String editContactForm(@PathVariable UUID id, Model model) throws NoResourceFoundException
    {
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
    public String editContact(@PathVariable UUID id, @ModelAttribute Contact contact) throws NoResourceFoundException
    {
        getContactIfExistsOrThrow(id, HttpMethod.POST);
        contactsService.updateContact(id, contact);

        return REDIRECT_TO_INDEX;
    }

    @GetMapping(value = "/contact/delete/{id}")
    public String deleteContact(@PathVariable UUID id) throws NoResourceFoundException
    {
        getContactIfExistsOrThrow(id, HttpMethod.GET);
        contactsService.deleteContact(id);

        return REDIRECT_TO_INDEX;
    }

    private Contact getContactIfExistsOrThrow(UUID id, HttpMethod method) throws NoResourceFoundException
    {
        var optContact = contactsService.getContactById(id);
        if (optContact.isEmpty())
            throw new NoResourceFoundException(method, "Contact with id " + id + " not found");

        return optContact.get();
    }
}
