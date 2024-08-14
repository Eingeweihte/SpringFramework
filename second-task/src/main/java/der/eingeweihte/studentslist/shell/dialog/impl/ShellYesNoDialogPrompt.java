package der.eingeweihte.studentslist.shell.dialog.impl;

import der.eingeweihte.studentslist.shell.dialog.ShellDialogPrompt;
import org.jline.reader.LineReader;
import org.jline.terminal.Terminal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * Intended for y/n pattern dialogs. Clarifies from user about his intentions <p />
 * <table>
 *   <tr>
 *     <td>{@code YES}</td>
 *     <td>{@code yes}</td>
 *     <td>{@code Y}</td>
 *     <td>{@code y}</td>
 *     <td></td>
 *     <td>for {@code true} returns</td>
 *   </tr>
 *   <tr>
 *     <td>{@code NO}</td>
 *     <td>{@code no}</td>
 *     <td>{@code N}</td>
 *     <td>{@code n}</td>
 *     <td>{@code <empty_string>}</td>
 *     <td>for {@code false} returns (default value)</td>
 *   </tr>
 * </table>
 * <b>Note:</b> Input user answer is handled {@link String#strip()} method!
 */
@Component
public class ShellYesNoDialogPrompt implements ShellDialogPrompt<Boolean>
{
    private static final String PROMPT_MSG =
        String.format("Are you sure? (yes/%s) > ", highlight("no"));

    private final Terminal terminal;
    private final LineReader lineReader;

    @Autowired
    public ShellYesNoDialogPrompt(Terminal terminal, @Lazy LineReader lineReader)
    {
        this.terminal = terminal;
        this.lineReader = lineReader;
    }

    /**
     * @return {@code true} - if user is affirmed his intentions, otherwise {@code false}
     */
    @Override
    public Boolean ask()
    {
        while (true)
        {
            terminal.writer().print(PROMPT_MSG);  // LineReader::readLine(String)
                                                  // is losing string highlights
            String ans = lineReader.readLine().strip();
            switch (ans.toLowerCase())
            {
                case "yes", "y" -> {
                    return true;
                }
                case "no", "n", "" -> {
                    return false;
                }
                default -> { }  // continue
            }
        }
    }

    /**
     * Applies message formatting: bold, underline
     *
     * @return pretty output message
     */
    @SuppressWarnings("SameParameterValue")
    private static String highlight(String message)
    {
        return "\033[1m" + "\033[4m" + message + "\u001B[0m";
    }
}
