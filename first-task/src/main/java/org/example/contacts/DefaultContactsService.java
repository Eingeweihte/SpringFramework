package org.example.contacts;

import jakarta.annotation.PostConstruct;
import org.example.parsing.AbstractContactParseService;
import org.example.parsing.ParseService;
import org.example.storage.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class DefaultContactsService implements ContactsService<Contact>
{
    private static final Logger log = LoggerFactory.getLogger(DefaultContactsService.class);

    private final FileStorageService fileStorageService;
    private final ParseService<List<String>, HashSet<Contact>> parseService;
    private final Environment environment;

    @Value("${app.default-contacts-path}")
    private String defaultContactsPath;

    @Value("${app.file-for-save}")
    private String fileForSave;

    private HashSet<Contact> contactsSet = new HashSet<>();

    @Autowired
    public DefaultContactsService(
        FileStorageService fileStorageService,
        ParseService<List<String>, HashSet<Contact>> parseService,
        Environment environment
    )
    {
        this.fileStorageService = fileStorageService;
        this.parseService = parseService;
        this.environment = environment;
    }

    @Override
    public Collection<Contact> getAllContacts()
    {
        return contactsSet;
    }

    /**
     * @throws AlreadyExistsException
     *         if contact is already exist
     */
    @Override
    public void addContact(Contact contact) throws AlreadyExistsException
    {
        if (contactsSet.contains(contact))
            throw new AlreadyExistsException("Contact is already exists");

        contactsSet.add(contact);
    }

    /**
     * @throws NoSuchElementException
     *         if contact specified by email is not exist
     * @throws IllegalArgumentException
     *         if email is incorrect
     */
    @Override
    public void removeContactByEmail(String email) throws NoSuchElementException, IllegalArgumentException
    {
        if (AbstractContactParseService.isCorrectEmail(email))
        {
            boolean success = contactsSet.removeIf(contact -> contact.getEmail().equals(email));

            if (!success)
                throw new NoSuchElementException("Contact is not exist");
        }
        else
            throw new IllegalArgumentException("Email is incorrect");
    }

    /**
     * Saves contacts to file by path {@code app.file-for-save} specified by config-file
     */
    @Override
    public void saveAllContactsToFile()
    {
        var builder = new StringBuilder();
        contactsSet.forEach( elem -> builder.append(elem.toCsvLikeString()).append("\n") );

        fileStorageService.writeToFile(Path.of(fileForSave), builder.toString());
    }

    /**
     * Checks {@link Environment} profiles. If profile 'init' is found
     * load contacts from file by path {@code default-contacts-path} specified by config-file
     */
    @PostConstruct
    private void initContactsFromFile()
    {
        if ( environment.acceptsProfiles(Profiles.of("init")) )
        {
            log.debug("Profile 'init' found. Loading default contacts from [{}]", defaultContactsPath);

            var lines = fileStorageService.readFromFile(Path.of(defaultContactsPath));
            this.contactsSet = parseService.parse(lines);
        }
    }
}
