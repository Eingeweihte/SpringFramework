package der.eingeweihte.studentslist.util.impl;

import de.vandermeer.asciitable.AsciiTable;
import de.vandermeer.skb.interfaces.transformers.textformat.TextAlignment;
import der.eingeweihte.studentslist.data.SelfDescribable;

import java.util.Collection;

/**
 * Compared to {@link AsciiTable}:
 * <ul>
 *     <li>
 *         added {@link #renderAndClear(Collection)} method which convert
 *         {@code T extends }{@link SelfDescribable} objects {@link Collection}
 *         to ASCII table, then calls {@link #renderAndClear()}
 *     </li>
 *     <li>
 *         added {@link #renderAndClear(SelfDescribable)} method which convert
 *         {@code T extends }{@link SelfDescribable} object to ASCII table,
 *         then calls {@link #renderAndClear()}
 *     </li>
 *     <li>
 *         added {@link #renderAndClear()} method which performs drop table state after render. <p />
 *         Also, applies 'centre alignment' and 'left+right padding' styles
 *     </li>
 * </ul>
 */
public class DefaultAsciiTable extends AsciiTable
{
    @SuppressWarnings("FieldCanBeLocal")
    private final String NOTHING_STR = "< nothing >";

    /**
     * Convert {@code T extends }{@link SelfDescribable} objects {@link Collection}
     * to ASCII table, then calls {@link #renderAndClear()}
     *
     * @param collection
     *        {@link Collection}{@code <T>} where {@code T extends }{@link SelfDescribable}
     *
     * @return ASCII table as {@link String}
     */
    public <T extends SelfDescribable> String renderAndClear(Collection<T> collection)
    {
        addRule();
        if (collection.isEmpty())
            addRow(NOTHING_STR);
        else
        {
            var header = collection.iterator().next().getPropsNames();
            addRow(header);
            addRule();
            for (var elem : collection)
                addRow(elem.toCollection());
        }
        addRule();

        return renderAndClear();
    }

    /**
     * Convert {@code T extends }{@link SelfDescribable} object
     * to ASCII table, then calls {@link #renderAndClear()}
     *
     * @param selfDescribable
     *        any type {@code T} which {@code T extends }{@link SelfDescribable}
     * @return ASCII table as {@link String}
     */
    public <T extends SelfDescribable> String renderAndClear(T selfDescribable)
    {
        addRule();
        addRow(selfDescribable.getPropsNames());
        addRule();
        addRow(selfDescribable.toCollection());
        addRule();

        return renderAndClear();
    }

    /**
     * Performs drop table state after {@link #render()} call <p />
     * Also, applies 'centre alignment' and 'left+right padding' styles
     *
     * @return ASCII table as {@link String}
     */
    public String renderAndClear()
    {
        setTextAlignment(TextAlignment.CENTER);
        setPaddingLeftRight(1);

        String table = render().concat("\n\n");
                                  // DROP TABLE STATE:
        rows.clear();             // - Clear LinkedList which contains rows & 'rule rows'
        colNumber = 0;            // - Drop columns number

        return table;
    }
}
