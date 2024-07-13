package org.example;

import static java.lang.System.out;

import org.example.contacts.AlreadyExistsException;
import org.example.contacts.Contact;
import org.example.contacts.ContactsService;
import org.example.parsing.ParseException;
import org.example.parsing.ParseService;
import org.example.storage.FileStorageException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;

@Component
public class ContactsController
{
    private final ContactsService<Contact> contactsService;
    private final ParseService<String, Contact> parseService;

    private static final String HELP_OUTPUT = """
        Usage:
            ADD <name>; <phone_number>; <email_address> - add new contact
            LIST                                        - print all contacts
            DELETE <email_address>                      - delete contact
            SAVE                                        - save all contacts to file
            EXIT                                        - close the application
        """;

    @Autowired
    public ContactsController(
        ContactsService<Contact> contactsService,
        ParseService<String, Contact> parseService
    )
    {
        this.contactsService = contactsService;
        this.parseService = parseService;
    }

    public void handleUserInput(String input)
    {
        var split = input.split(" ", 2);
        var cmd = split[0];
        var args = split.length == 2 ? split[1] : "";

        switch (cmd.toLowerCase())
        {
            case "add" -> {
                try
                {
                    var contact = parseService.parse(args);
                    contactsService.addContact(contact);
                    out.println(infoFormat("Account added successfully"));
                }
                catch (ParseException | AlreadyExistsException e)
                {
                    out.println(errorFormat(e.getMessage()));
                }
            }
            case "list" -> {
                out.println("List of contacts:");
                contactsService.getAllContacts()
                    .forEach(contact -> out.println("\t" + contact));
                out.println();
            }
            case "delete" -> {
                try
                {
                    contactsService.removeContactByEmail(args.strip());
                    out.println(infoFormat("Contact deleted successfully"));
                }
                catch (NoSuchElementException | IllegalArgumentException e)
                {
                    out.println(errorFormat(e.getMessage()));
                }
            }
            case "save" -> {
                try
                {
                    contactsService.saveAllContactsToFile();
                    out.println(infoFormat("Contact list saved successfully"));
                }
                catch (FileStorageException e)
                {
                    out.println(errorFormat(e.getMessage()));
                }
            }
            case "exit" -> App.close();
            default -> out.println(HELP_OUTPUT);
        }
    }

    /**
     * Black font, red background
     * @return colored formatted {@link String} intended for error message
     */
    private String errorFormat(String msg)
    {
        return "\t" + "\u001B[30m" + "\u001B[41m" +" # " + msg + " " + "\u001B[0m" + "\n";
    }

    /**
     * Black font, green background
     * @return colored formatted {@link String} intended for information message
     */
    private String infoFormat(String msg)
    {
        return "\t" + "\u001B[30m" + "\u001B[42m" +" > " + msg + " " + "\u001B[0m" + "\n";
    }
}
