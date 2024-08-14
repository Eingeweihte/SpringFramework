package der.eingeweihte.studentslist.service.impl;

import der.eingeweihte.studentslist.data.Student;
import der.eingeweihte.studentslist.event.publisher.NotificationEventPublisher;
import der.eingeweihte.studentslist.exception.AlreadyExistsException;
import der.eingeweihte.studentslist.exception.FileStorageException;
import der.eingeweihte.studentslist.service.FileStorageService;
import der.eingeweihte.studentslist.service.StudentsListService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.*;

@Service
public class DefaultStudentsListService implements StudentsListService<Student, UUID>
{
    private final FileStorageService<HashMap<UUID, Student>> fileStorageService;
    private final NotificationEventPublisher notificationEventPublisher;

    private HashMap<UUID, Student> students = new HashMap<>();

    @Value("#{new Boolean('${app.load-default-students.active}')}")
    private boolean hasRequireLoadDefStudents;

    @Value("${app.load-default-students.filepath}")
    private String defStudentsFilepath;

    @Autowired
    public DefaultStudentsListService(
        FileStorageService<HashMap<UUID, Student>> fileStorageService,
        NotificationEventPublisher notificationEventPublisher
    )
    {
        this.fileStorageService = fileStorageService;
        this.notificationEventPublisher = notificationEventPublisher;
    }

    /**
     * @throws AlreadyExistsException
     *         if same student already exist (not reachable yet)
     * @throws IllegalArgumentException
     *         if age is invalid
     */
    @Override
    public void addStudent(Student student) throws AlreadyExistsException, IllegalArgumentException
    {
        if (students.containsValue(student))                             // Since there can be multiple students with
            throw new AlreadyExistsException("Student already exists");  // the same names and ages, this check
                                                                         // is meaningless and is left for the future,
                                                                         // which will never come
        validateAge(student.getAge());

        var uuid = UUID.randomUUID();
        student.setId(uuid);
        students.put(uuid, student);
    }

    @Override
    public Collection<Student> getAllStudents()
    {
        return students.values();
    }

    /**
     * @throws NoSuchElementException
     *         if student not found
     */
    @Override
    public Student getStudent(UUID id) throws NoSuchElementException
    {
        checkStudentForExist(id);

        return students.get(id);
    }

    /**
     * @throws NoSuchElementException
     *         if student not found
     * @throws IllegalArgumentException
     *         if age is invalid
     */
    @Override
    public void updateStudent(UUID id, Student student) throws NoSuchElementException, IllegalArgumentException
    {
        checkStudentForExist(id);
        validateAge(student.getAge());

        students.get(id).updateProps(student);
    }

    /**
     * @throws NoSuchElementException
     *         if student not found
     */
    @Override
    public void deleteStudent(UUID id) throws NoSuchElementException
    {
        checkStudentForExist(id);
        students.remove(id);
    }

    @Override
    public void dropAllStudents()
    {
        students.clear();
    }

    /**
     * @throws InvalidPathException
     *         if {@code filepath} is invalid
     * @throws FileStorageException
     *         if some errors occurred while saving file
     */
    @Override
    public void saveStudentsListToFile(String filepath) throws InvalidPathException, FileStorageException
    {
        fileStorageService.writeToFile(Path.of(filepath), students);
    }

    @PostConstruct
    void init()
    {
        if (hasRequireLoadDefStudents)
        {
            try
            {
                students = fileStorageService.readFromFile(Path.of(defStudentsFilepath));
            }
            catch (FileStorageException fileStorageException)
            {
                notificationEventPublisher.publishFailureEvent(
                    String.format(
                        "Unable to load default students list from [%s]. " +
                            "File is corrupted or not Serialized-Java-Data" +
                            "or not exist either takes place security problem",
                        defStudentsFilepath
                    )
                );
            }
            catch (InvalidPathException invalidPathException)  // Throws by Path.of()
            {
                notificationEventPublisher.publishFailureEvent(
                    String.format(
                        "Unable to load default students list. File path [%s] is invalid",
                        defStudentsFilepath
                    )
                );
            }
        }
    }

    private void validateAge(Integer age)
    {
        if (age != null && age < 0)
            throw new IllegalArgumentException("Student age cannot be negative");
    }

    private void checkStudentForExist(UUID id)
    {
        if (!students.containsKey(id))
            throw new NoSuchElementException(String.format("Student with id '%s' is not found", id));
    }
}
