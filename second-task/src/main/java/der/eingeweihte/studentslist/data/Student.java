package der.eingeweihte.studentslist.data;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@Scope(BeanDefinition.SCOPE_PROTOTYPE)
@Data
@EqualsAndHashCode(callSuper = false)  // "Generating without a call to superclass" warn suppression
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Student extends SelfDescribable
{
    UUID id;
    String firstName;
    String lastName;
    Integer age;

    /**
     * Intended for data-object partial update.
     * Performs an update {@code this} object fields values from non-{@code null} fields values target object
     *
     * @param student
     *        other (target) {@link Student} instance
     *
     * @throws NullPointerException
     *         if (target) student is {@code null}
     */
    public void updateProps(Student student) throws NullPointerException
    {
        try
        {
            var fields = this.getClass().getDeclaredFields();

            for (var field : fields)
            {
                var val = field.get(student);

                if (val != null)
                    field.set(this, val);
            }
        }
        catch (IllegalAccessException ignored) { }  // Fields are always accessible for Field.get();
                                                    // specified object for Field.set()
                                                    // is always instance of this class (or null);
    }                                               // NullPointerException is pushed through to the upstairs call

    @Override
    public String toString()
    {
        return String.format(
            "ID: %s | First name: %s | Last name: %s | Age: %d y.o.",
            id, firstName, lastName, age
        );
    }
}
