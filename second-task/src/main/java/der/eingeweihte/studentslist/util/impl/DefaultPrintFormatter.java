package der.eingeweihte.studentslist.util.impl;

import der.eingeweihte.studentslist.util.PrintFormatter;

/**
 * Converts user-intended messages as pretty-output
 */
public class DefaultPrintFormatter implements PrintFormatter
{
    /**
     * Black font, green background
     * @return colored formatted {@link String} intended for information messages
     */
    public String infoFormat(String msg)
    {
        return "\n\t" + "\u001B[30m" + "\u001B[42m" +" > " + msg + " " + "\u001B[0m" + "\n";
    }

    @Override
    public String warnFormat(String msg)
    {
        return errorFormat(msg);
    }

    /**
     * Black font, red background
     * @return colored formatted {@link String} intended for error messages
     */
    public String errorFormat(String msg)
    {
        return "\n\t" + "\u001B[30m" + "\u001B[41m" +" # " + msg + " " + "\u001B[0m" + "\n";
    }

    @Override
    public String fatalFormat(String msg)
    {
        return errorFormat(msg);
    }
}
