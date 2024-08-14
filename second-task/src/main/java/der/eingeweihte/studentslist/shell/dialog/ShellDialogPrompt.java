package der.eingeweihte.studentslist.shell.dialog;

/**
 * Intended for user CLI-dialogs generalization
 *
 * @param <T> returned type of handled user answer
 */
public interface ShellDialogPrompt<T>
{
    /**
     * Asking and get answer
     *
     * @return object of handled user answer
     */
    T ask();
}
