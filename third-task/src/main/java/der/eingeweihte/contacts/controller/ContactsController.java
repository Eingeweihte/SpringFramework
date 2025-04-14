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

/**
 * It is the {@link Controller @Controller}, which contains several endpoints intended for managing contact list
 * network requests.
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class ContactsController
{
    private static final String REDIRECT_TO_INDEX = "redirect:/";

    private final ContactsService<Contact, UUID> contactsService;

    /**
     * Example:
     * <blockquote><pre>
     * GET /
     * </pre></blockquote>
     *
     * @param model   {@link Model} to provide a usable data to view.
     * @param request {@link HttpServletRequest} to logging request.
     *
     * @return {@code 200 OK} (with {@code index} view into body) - if successful.
     */
    @GetMapping("/")
    public String index(Model model, HttpServletRequest request)
    {
        logRequest(request);
        model.addAttribute("contacts", contactsService.getContacts());

        return "index";
    }

    /**
     * Example:
     * <blockquote><pre>
     * GET /contact/new
     * </pre></blockquote>
     *
     * @param model   {@link Model} to provide a usable data to view.
     * @param request {@link HttpServletRequest} to logging request.
     *
     * @return {@code 200 OK} (with {@code contact-attributes-form} view into body) - if successful.
     */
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

    /**
     * Example:
     * <blockquote><pre>
     * POST /contact/new
     *
     * application/x-www-form-urlencoded {
     *   "firstname" = "...",
     *   "lastname" = "...",
     *   "email" = "...",
     *   "phone" = "..."
     * }
     * </pre></blockquote>
     *
     * @param contact a {@link Contact} instance acquired via {@link ModelAttribute @ModelAttribute}.
     * @param request {@link HttpServletRequest} to logging request.
     *
     * @return {@code 302 Found} - redirect to {@link #index(Model, HttpServletRequest)} - if successful.
     *
     * @throws ContactsServiceException if the {@code contact} data acquired via model attribute is invalid.
     */
    @PostMapping("/contact/new")
    public String createContact(@ModelAttribute Contact contact, HttpServletRequest request)
        throws ContactsServiceException
    {
        logRequest(request);
        contactsService.addContact(contact);

        return REDIRECT_TO_INDEX;
    }

    /**
     * Example:
     * <blockquote><pre>
     * GET /contact/edit/f04139a2-ebca-4415-b6be-f87a295963a6
     * </pre></blockquote>
     *
     * @param id      an item {@link UUID} acquired via {@link PathVariable @PathVariable}.
     * @param model   {@link Model} to provide a usable data to view.
     * @param request {@link HttpServletRequest} to logging request.
     *
     * @return {@code 200 OK} (with {@code contact-attributes-form} view into body) - if successful.
     *
     * @throws NoResourceFoundException if {@code id} is not found.
     */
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

    /**
     * Example:
     * <blockquote><pre>
     * POST /contact/edit/f04139a2-ebca-4415-b6be-f87a295963a6
     *
     * application/x-www-form-urlencoded {
     *   "firstname" = "...",
     *   "lastname" = "...",
     *   "email" = "...",
     *   "phone" = "..."
     * }
     * </pre></blockquote>
     *
     * @param id      an item {@link UUID} acquired via {@link PathVariable @PathVariable}.
     * @param contact {@link Contact} instance acquired via {@link ModelAttribute @ModelAttribute}.
     * @param request {@link HttpServletRequest} to logging request.
     *
     * @return {@code 302 Found} - redirect to {@link #index(Model, HttpServletRequest)} - if successful.
     *
     * @throws NoResourceFoundException if {@code id} is not found.
     * @throws ContactsServiceException if the {@code contact} data acquired via model attribute is invalid.
     */
    @PostMapping(value = "/contact/edit/{id}")
    public String editContact(@PathVariable UUID id, @ModelAttribute Contact contact, HttpServletRequest request)
        throws NoResourceFoundException, ContactsServiceException
    {
        logRequest(request);

        getContactIfExistsOrThrow(id, HttpMethod.POST);
        contactsService.updateContact(id, contact);

        return REDIRECT_TO_INDEX;
    }

    /**
     * Example:
     * <blockquote><pre>
     * GET /contact/delete/f04139a2-ebca-4415-b6be-f87a295963a6
     * </pre></blockquote>
     *
     * @param id      an item {@link UUID} acquired via {@link PathVariable @PathVariable}.
     * @param request {@link HttpServletRequest} to logging request.
     *
     * @return {@code 302 Found} - redirect to {@link #index(Model, HttpServletRequest)} - if successful.
     *
     * @throws NoResourceFoundException if {@code id} is not found.
     */
    @GetMapping(value = "/contact/delete/{id}")
    public String deleteContact(@PathVariable UUID id, HttpServletRequest request) throws NoResourceFoundException
    {
        logRequest(request);

        getContactIfExistsOrThrow(id, HttpMethod.GET);
        contactsService.deleteContact(id);

        return REDIRECT_TO_INDEX;
    }

    /**
     * Acquire a {@link Contact} instance from service via {@link ContactsService#getContactById(Object)}.
     * If {@link Optional#isPresent()} then returns {@link Optional#get()}
     * otherwise throws {@link NoResourceFoundException}.
     *
     * @param id     a contact {@link UUID}.
     * @param method a request HTTP method, it requires {@link NoResourceFoundException} constructor.
     *
     * @return {@link Contact} instance - if was found.
     *
     * @throws NoResourceFoundException if related instance was not found.
     */
    private Contact getContactIfExistsOrThrow(UUID id, HttpMethod method) throws NoResourceFoundException
    {
        log.debug("getContactIfExistsOrThrow(UUID, HttpMethod): id={}, method={})", id, method);

        var optContact = contactsService.getContactById(id);
        if (optContact.isPresent())
            return optContact.get();

        throw new NoResourceFoundException(method, "Contact with id " + id + " not found");
    }

    /**
     * Just logs an incoming {@link HttpServletRequest}. It's it method, source, destination and parameter set.
     *
     * @param request an incoming request.
     */
    private void logRequest(HttpServletRequest request)
    {
        if (log.isDebugEnabled())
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
}
