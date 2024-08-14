package der.eingeweihte.studentslist.service.impl;

import der.eingeweihte.studentslist.AppTestConfig;
import der.eingeweihte.studentslist.data.Student;
import der.eingeweihte.studentslist.service.FileStorageService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SuppressWarnings("SpringBootApplicationProperties")
@SpringBootTest(properties = "app.load-default-students.active=false")
@Import(AppTestConfig.class)
@DisplayName("der.eingeweihte.studentslist.service.impl.DefaultStudentsListService tests")
public class DefaultStudentsListServiceTests
{
    private final ApplicationContext context;

    private final DefaultStudentsListService studentsListService;
    private final FileStorageService<HashMap<UUID, Student>> fileStorageService;

    @Autowired
    public DefaultStudentsListServiceTests(
        ApplicationContext context,
        DefaultStudentsListService studentsListService,
        FileStorageService<HashMap<UUID, Student>> fileStorageService
    )
    {
        this.context = context;
        this.studentsListService = studentsListService;
        this.fileStorageService = fileStorageService;
    }

    @Test
    @DisplayName("Add and get 1 correct student")
    void addCorrectStudent()
    {
        var student = context.getBean(Student.class, null, "Lucas", "Silva", 42);
        studentsListService.addStudent(student);

        var addedStudent = studentsListService.getStudent(student.getId());
        var sameStudent = context.getBean(Student.class, student.getId(), "Lucas", "Silva", 42);
        assertThat(addedStudent).isEqualTo(sameStudent);
    }

    @Test
    @DisplayName("Add 1 student: negative age")
    void addNegativeAgeStudent()
    {
        var student = context.getBean(Student.class, null, "Lucas", "Silva", -1);

        assertThatThrownBy(() -> studentsListService.addStudent(student))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Student age cannot be negative");
    }

    @Test
    @DisplayName("Get non-existent student")
    public void getNonExistentStudent()
    {
        assertThatThrownBy(() -> studentsListService.getStudent(UUID.randomUUID()))
            .isInstanceOf(NoSuchElementException.class)
            .hasMessageEndingWith("not found");
    }

    @Test
    @DisplayName("Correct update student")
    public void correctUpdateStudent()
    {
        var student = context.getBean(Student.class, null, "Lucas", "Silva", 42);
        studentsListService.addStudent(student);

        var targetStudent = context.getBean(Student.class, null, "Sebastian", null, null);  // First name
        studentsListService.updateStudent(student.getId(), targetStudent);                         // only update

        var updatedStudent = studentsListService.getStudent(student.getId());
        var sameStudent = context.getBean(Student.class, student.getId(), "Sebastian", "Silva", 42);
        assertThat(updatedStudent).isEqualTo(sameStudent);
    }

    @Test
    @DisplayName("Update non-existent student")
    public void updateNonExistentStudent()
    {
        var student = context.getBean(Student.class, null, "Isabella", "Caruso", 42);

        assertThatThrownBy(() -> studentsListService.updateStudent(UUID.randomUUID(), student))
            .isInstanceOf(NoSuchElementException.class)
            .hasMessageEndingWith("not found");
    }

    @Test
    @DisplayName("Update student: negative age")
    public void updateNegativeAgeStudent()
    {
        var student = context.getBean(Student.class, null, "Sofia", "Martinez", 42);
        studentsListService.addStudent(student);

        var targetStudent = context.getBean(Student.class, null, null, null, -1);  // Age only update
        assertThatThrownBy(() -> studentsListService.updateStudent(student.getId(), targetStudent))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Student age cannot be negative");
    }

    @Test
    @DisplayName("Correct delete student")
    public void correctDeleteStudent()
    {
        var student = context.getBean(Student.class, null, "Amelia", "Wright", 42);
        studentsListService.addStudent(student);

        studentsListService.getStudent(student.getId());  // Should not throw NoSuchElementException

        studentsListService.deleteStudent(student.getId());
        assertThatThrownBy(() -> studentsListService.getStudent(student.getId()))
            .isInstanceOf(NoSuchElementException.class)
            .hasMessageEndingWith("not found");
    }

    @Test
    @DisplayName("Delete non-existent student")
    public void deleteNonExistentStudent()
    {
        assertThatThrownBy(() -> studentsListService.deleteStudent(UUID.randomUUID()))
            .isInstanceOf(NoSuchElementException.class)
            .hasMessageEndingWith("not found");
    }

    @Test
    @DisplayName("Drop all students")
    public void dropAllStudents()
    {
        assertThat(studentsListService.getAllStudents().isEmpty())
            .isFalse();

        studentsListService.dropAllStudents();
        assertThat(studentsListService.getAllStudents().isEmpty())
            .isTrue();
    }

    @Test
    @DisplayName("Save students list to file")
    public void saveStudentsListToFile()
    {
        String strPath = "./test-students.data";
        Path path = Path.of(strPath);

        var student = context.getBean(Student.class, null, "Emma", "Richardson", 42);
        studentsListService.addStudent(student);

        studentsListService.saveStudentsListToFile(strPath);
        var hashMapFromFile = fileStorageService.readFromFile(path);
        assertThat(studentsListService.getAllStudents().toArray())
            .isEqualTo(hashMapFromFile.values().toArray());

        try
        {
            Files.delete(path);
        }
        catch (IOException ignored) { }
    }
}
