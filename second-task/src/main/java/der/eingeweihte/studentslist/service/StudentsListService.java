package der.eingeweihte.studentslist.service;

import der.eingeweihte.studentslist.exception.AlreadyExistsException;
import der.eingeweihte.studentslist.exception.FileStorageException;

import java.util.Collection;
import java.util.NoSuchElementException;

/**
 * @param <T> student type
 * @param <I> student id type
 */
public interface StudentsListService<T, I>
{
    /**
     * @throws AlreadyExistsException
     *         if student is already exist
     */
    void addStudent(T student) throws AlreadyExistsException;

    /**
     * @return {@link Collection} of {@code <T>} (student type), which contains this students list app
     */
    Collection<T> getAllStudents();

    /**
     * @return new {@code <T>} (student type) instance (via spring context)
     * specified by {@code <I>} id
     *
     * @throws NoSuchElementException
     *         if student specified by {@code <I>} id is not exist
     */
    T getStudent(I id) throws NoSuchElementException;

    /**
     * @throws NoSuchElementException
     *         if {@code <T>} student specified by {@code <I>} id is not exist
     */
    void updateStudent(I id, T student) throws NoSuchElementException;

    /**
     * @throws NoSuchElementException
     *         if {@code <T>} student specified by {@code <I>} id is not exist
     */
    void deleteStudent(I id) throws NoSuchElementException;

    void dropAllStudents();

    /**
     * @throws FileStorageException
     *         if some errors occurred while saving file
     */
    void saveStudentsListToFile(String filepath) throws FileStorageException;
}
