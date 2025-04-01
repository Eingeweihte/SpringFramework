package der.eingeweihte.contacts.controller;

import der.eingeweihte.contacts.dto.Contact;
import der.eingeweihte.contacts.service.ContactsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ContactsController
{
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
        model.addAttribute("header", "New Contact");
        model.addAttribute("action", "/contact/new");
        model.addAttribute("contact", new Contact());
        model.addAttribute("contacts", contactsService.getContacts());

        return "contact-attributes-form";
    }

    @PostMapping("/contact/new")
    public String createContact(@ModelAttribute Contact contact)
    {
        contactsService.addContact(contact);

        return "redirect:/";
    }

    @GetMapping("/contact/edit/{id}")
    public String editContactForm(@PathVariable UUID id, Model model)
    {
        var optContact = contactsService.getContactById(id);
        if (optContact.isEmpty())
            return "redirect:/";

        var contact = optContact.get();

        var header = String.format(
            "Edit contact '%s %s'",
            contact.getFirstname(), contact.getLastname()
        );

        model.addAttribute("header", header);
        model.addAttribute("action", "/contact/edit/" + id);
        model.addAttribute("contact", contact);
        model.addAttribute("contacts", contactsService.getContacts());

        return "contact-attributes-form";
    }

    @RequestMapping(value = "/contact/edit/{id}", method = { RequestMethod.PUT, RequestMethod.POST })
    public String editContact(@PathVariable UUID id, @ModelAttribute Contact contact)
    {
        contactsService.updateContact(id, contact);

        return "redirect:/";
    }

    @RequestMapping(value = "/contact/delete/{id}", method = { RequestMethod.DELETE, RequestMethod.GET })
    public String deleteContact(@PathVariable UUID id)
    {
        contactsService.deleteContact(id);

        return "redirect:/";
    }

    @ExceptionHandler({ MethodArgumentTypeMismatchException.class })
    public String exceptionHandler()
    {
        return "redirect:/";
    }
}
