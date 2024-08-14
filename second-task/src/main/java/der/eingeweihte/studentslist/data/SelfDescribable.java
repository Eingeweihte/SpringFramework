package der.eingeweihte.studentslist.data;

import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Intended for POJO-classes. Provides methods:
 * <ul>
 *     <li>
 *         {@link #toCollection()} - converts data object to {@link Collection} of
 *         it's fields values as {@link String}'s
 *     </li>
 *     <li>
 *         {@link #getPropsNames()} - returns {@link List} of {@link String}'s
 *         which represent fields names of data object
 *     </li>
 *     <li>
 *         {@link #isAllPropsFilledIn()} - checks any fields for {@code null} value
 *     </li>
 * </ul>
 * All of them uses Reflection API for work
 */
@Slf4j
public abstract class SelfDescribable implements Serializable
{
    @SuppressWarnings("FieldCanBeLocal")
    private final String UNKNOWN_STR = "< unknown >";

    /**
     * @return {@link Collection} of fields values as {@link String}'s
     */
    public Collection<String> toCollection()
    {
        var fields = this.getClass().getDeclaredFields();
        var vals = new ArrayList<String>(fields.length);

        Object object;
        for (var field : fields)
        {
            String str = (object = getFieldVal(field)) == null
                             ? UNKNOWN_STR
                             : object.toString();
            vals.add(str);
        }

        return vals;
    }

    /**
     * @return {@link List} of {@link String}'s which represent class fields names
     */
    public List<String> getPropsNames()
    {
        return Arrays
                   .stream(this.getClass().getDeclaredFields())
                   .map(Field::getName)
                   .toList();
    }

    /**
     * @return {@code true} - if none of fields is {@code null}
     */
    public boolean isAllPropsFilledIn()
    {
        var fields = this.getClass().getDeclaredFields();

        for (var field : fields)
            if (getFieldVal(field) == null)
                return false;

        return true;
    }

    /**
     * @param field
     *        class {@link Field}, which contains desired value
     *
     * @return desired value as {@link Object} which field contains.
     *         If field contains {@code null} → returns {@code null}
     */
    private Object getFieldVal(Field field)
    {
        try
        {
            field.setAccessible(true);
            return field.get(this);
        }
        catch (IllegalAccessException exception)
        {
            log.error(
                "Cannot read object ({}) properties: {}",
                this.getClass().getName(),
                exception.getMessage()
            );
            log.debug(
                "Error while accessing fields of class {}: {}",
                this.getClass().getName(),
                exception.getMessage(),
                exception
            );

            return null;
        }
    }
}
