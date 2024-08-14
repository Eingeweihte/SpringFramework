package der.eingeweihte.studentslist.util;

/**
 * Implementations are converts user-intended messages as pretty-output
 */
public interface PrintFormatter
{
    String infoFormat(String msg);

    String warnFormat(String msg);

    String errorFormat(String msg);

    String fatalFormat(String msg);
}
