package der.eingeweihte.contacts.repository.mapper;

import der.eingeweihte.contacts.dto.Contact;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

/**
 * It is the {@link Contact}'s {@link RowMapper}, which is responsible for mapping a DB's row of data to a contact
 * object.
 */
public class ContactRowMapper implements RowMapper<Contact>
{
    @Override
    public Contact mapRow(ResultSet rs, int rowNum) throws SQLException
    {
        var contact = new Contact();
        contact.setId(UUID.fromString(rs.getString(Contact.Fields.id)));
        contact.setFirstname(rs.getString(Contact.Fields.firstname));
        contact.setLastname(rs.getString(Contact.Fields.lastname));
        contact.setEmail(rs.getString(Contact.Fields.email));
        contact.setPhone(rs.getString(Contact.Fields.phone));

        return contact;
    }
}
