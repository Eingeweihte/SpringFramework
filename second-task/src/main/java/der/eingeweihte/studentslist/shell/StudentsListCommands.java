package der.eingeweihte.studentslist.shell;

import der.eingeweihte.studentslist.data.Student;
import der.eingeweihte.studentslist.event.publisher.NotificationEventPublisher;
import der.eingeweihte.studentslist.exception.AlreadyExistsException;
import der.eingeweihte.studentslist.exception.FileStorageException;
import der.eingeweihte.studentslist.service.StudentsListService;
import der.eingeweihte.studentslist.shell.dialog.ShellDialogPrompt;
import der.eingeweihte.studentslist.util.impl.DefaultAsciiTable;
import org.jline.terminal.Terminal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.core.convert.ConversionFailedException;
import org.springframework.shell.command.CommandExecution;
import org.springframework.shell.command.CommandHandlingResult;
import org.springframework.shell.command.annotation.Command;
import org.springframework.shell.command.annotation.ExceptionResolver;
import org.springframework.shell.command.annotation.Option;
import org.springframework.stereotype.Component;

import java.nio.file.InvalidPathException;
import java.util.NoSuchElementException;
import java.util.UUID;

@Component
@Command(group = "Student list commands")
public class StudentsListCommands
{
    private final ApplicationContext context;
    private final Terminal terminal;

    private final StudentsListService<Student, UUID> studentsListService;
    private final DefaultAsciiTable asciiTable;
    private final NotificationEventPublisher notificationEventPublisher;
    private final ShellDialogPrompt<Boolean> shellYesNoDialogPrompt;

    @Autowired
    public StudentsListCommands(
        ApplicationContext context,
        Terminal terminal,
        StudentsListService<Student, UUID> studentsListService,
        DefaultAsciiTable asciiTable,
        NotificationEventPublisher notificationEventPublisher,
        @Qualifier("shellYesNoDialogPrompt") ShellDialogPrompt<Boolean> shellYesNoDialogPrompt
    )
    {
        this.context = context;
        this.terminal = terminal;
        this.studentsListService = studentsListService;
        this.asciiTable = asciiTable;
        this.notificationEventPublisher = notificationEventPublisher;
        this.shellYesNoDialogPrompt = shellYesNoDialogPrompt;
    }

    /**
     * Examples:
     * <blockquote><pre>
     * add-student --first-name <fname> --last-name <lname> --age <age>
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * as -f <fname> -l <lname> -a <age>
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * as <fname> <lname> <age>
     * </pre></blockquote>
     */
    @Command(
        command = "add-student",
        alias = "as",
        description = "Adds new student to list"
    )
    public void addStudent(
        @Option(
            required = true,
            longNames = "first-name",
            shortNames = 'f',
            label = "<first_name>"
        ) String firstName,
        @Option(
            required = true,
            longNames = "last-name",
            shortNames = 'l',
            label = "<last_name>"
        ) String lastName,
        @Option(
            required = true,
            shortNames = 'a',
            label = "<age>",
            description = "Age must be an integer value"
        ) Integer age
    )
    {
        var student = context.getBean(Student.class, null, firstName, lastName, age);
        studentsListService.addStudent(student);

        notificationEventPublisher.publishSuccessEvent(
            String.format("Student '%s' is successfully added to list", student.getId())
        );
    }

    /**
     * Examples:
     * <blockquote><pre>
     * print-students
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * psl
     * </pre></blockquote>
     *
     * @return ASCII-table which contains list of all students info
     */
    @Command(
        command = "print-students",
        alias = "psl",
        description = "Prints students list"
    )
    public String printAllStudents()
    {
        var students = studentsListService.getAllStudents();
        return asciiTable.renderAndClear(students);
    }

    /**
     * Examples:
     * <blockquote><pre>
     * print-student --id <id>
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * ps -i <id>
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * ps <id>
     * </pre></blockquote>
     *
     * @return ASCII-table which contains students info
     */
    @Command(
        command = "print-student",
        alias = "ps",
        description = "Prints student info by id"
    )
    public String printStudent(
        @Option(
            required = true,
            shortNames = 'i',
            label = "<student_id>"
        ) String id
    )
    {
        var student = studentsListService.getStudent(UUID.fromString(id));
        return asciiTable.renderAndClear(student);
    }

    /**
     * Examples:
     * <blockquote><pre>
     * update-student --id <id> --first-name <fname> --last-name <lname> --age <age>
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * us -i <id> -f <fname> -l <lname> -a <age>
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * us <id> <fname> <lname> <age>
     * </pre></blockquote>
     */
    @Command(
        command = "update-student",
        alias = "us",
        description = "Updates student info by id"
    )
    public void updateStudent(
        @Option(
            required = true,
            shortNames = 'i',
            label = "<student_id>"
        ) String id,
        @Option(
            longNames = "first-name",
            shortNames = 'f',
            label = "<first_name>"
        ) String firstName,
        @Option(
            longNames = "last-name",
            shortNames = 'l',
            label = "<last_name>"
        ) String lastName,
        @Option(
            shortNames = 'a',
            label = "<age>",
            description = "Age must be an integer value"
        ) Integer age
    )
    {
        var newStudent = context.getBean(Student.class, null, firstName, lastName, age);
        studentsListService.updateStudent(UUID.fromString(id), newStudent);

        notificationEventPublisher.publishSuccessEvent("Student is successfully updated");
        terminal.writer().println(printStudent(id));
    }

    /**
     * Examples:
     * <blockquote><pre>
     * delete-student --id <id>
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * ds -i <id>
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * ds <id>
     * </pre></blockquote>
     */
    @Command(
        command = "delete-student",
        alias = "ds",
        description = "Deletes student by id"
    )
    public void deleteStudent(
        @Option(
            required = true,
            shortNames = 'i',
            label = "<student_id>"
        ) String id
    )
    {
        studentsListService.deleteStudent(UUID.fromString(id));
        notificationEventPublisher.publishSuccessEvent("Student is successfully deleted");
    }

    /**
     * Examples:
     * <blockquote><pre>
     * drop-students
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * dsl
     * </pre></blockquote>
     */
    @Command(
        command = "drop-students",
        alias = "dsl",
        description = "Drops students list. All records will be permanently removed"
    )
    public void clearStudentsList()
    {
        if (shellYesNoDialogPrompt.ask())
        {
            studentsListService.dropAllStudents();
            notificationEventPublisher.publishSuccessEvent("All students are dropped");
        }
    }

    /**
     * Examples:
     * <blockquote><pre>
     * save
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * s
     * </pre></blockquote>
     * Will be selected default path - {@code ./students.data} <p />
     *
     * For specifying the path:
     * <blockquote><pre>
     * save --path <file_path>
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * s -p <file_path>
     * </pre></blockquote>
     * or
     * <blockquote><pre>
     * s <file_path>
     * </pre></blockquote>
     *
     * @param filePath URI-correct path to file
     */
    @Command(
        command = "save",
        alias = "s",
        description = "Saves students list to file"
    )
    public void saveToFile(
        @Option(
            defaultValue = "./students.data",
            longNames = "path",
            shortNames = 'p',
            label = "<file_path>"
        ) String filePath
    )
    {
        studentsListService.saveStudentsListToFile(filePath);

        notificationEventPublisher.publishSuccessEvent(
            String.format("Student list successfully saved to file [%s]", filePath)
        );
    }

    @ExceptionResolver({Exception.class})
    private CommandHandlingResult exceptionHandler(Exception exception)
    {
        String message = switch (exception)
        {
            case InvalidPathException invalidPathException ->                  // Throws by Path.of()
                "Transmitted path is invalid: " + invalidPathException.getMessage();

            case IllegalArgumentException illegalArgumentException ->          // Throws by UUID.fromString()
                "Transmitted argument is invalid: " +                          // as well as addStudent(Student) +
                    illegalArgumentException.getMessage();                     // updateStudent(UUID, Student)
                                                                               // from DefaultStudentsListService
            case AlreadyExistsException alreadyExistsException ->
                alreadyExistsException.getMessage();

            case NoSuchElementException noSuchElementException ->
                noSuchElementException.getMessage();

            case FileStorageException fileStorageException ->
                fileStorageException.getMessage();

            case CommandExecution.CommandParserExceptionsException ignored ->  // Throws by under-the-hood
                "Incorrect command usage. Use '-h' key to see required args";  // spring shell command parser

            case ConversionFailedException conversionFailedException ->        // Throws by under-the-hood
                "Transmitted argument value is invalid: " +                    // spring shell argument parser
                    conversionFailedException.getMessage();

            default ->
                exception.getClass().getSimpleName() + ": " + exception.getMessage();
        };

        notificationEventPublisher.publishFailureEvent(message);
        return CommandHandlingResult.of("");
    }
}
