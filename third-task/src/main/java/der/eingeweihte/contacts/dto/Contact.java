package der.eingeweihte.contacts.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;

import java.util.UUID;

/**
 * Default contact DTO. It is used during data transfer operations.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
@FieldNameConstants
public class Contact
{
    UUID id;
    String firstname;
    String lastname;
    String email;
    String phone;
}
