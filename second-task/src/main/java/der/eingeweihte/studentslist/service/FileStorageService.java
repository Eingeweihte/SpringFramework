package der.eingeweihte.studentslist.service;

import der.eingeweihte.studentslist.exception.FileStorageException;

import java.io.Externalizable;
import java.io.Serializable;
import java.nio.file.Path;

/**
 * @param <T> target content type: text / {@link Serializable} / {@link Externalizable} / etc.
 */
public interface FileStorageService<T>
{
    /**
     * @param path
     *     path to file
     * @param content
     *     target content which want to be written
     * @throws FileStorageException
     *     if some errors occurred while writing file
     */
    void writeToFile(Path path, T content) throws FileStorageException;

    /**
     * @param path
     *     path to file
     * @return target content type ({@code <T>}) instance
     * @throws FileStorageException
     *     if some errors occurred while reading from file
     */
    T readFromFile(Path path) throws FileStorageException;

    /**
     * @param path
     *     path to file
     * @param replaceableContent
     *     content which want to be rewritten
     * @param newContent
     *     target content
     * @throws FileStorageException
     *     if some errors occurred while updating file
     */
    void updateInFile(Path path, T replaceableContent, T newContent) throws FileStorageException;

    /**
     * @param path
     *     path to file
     * @param content
     *     content which want to be deleted
     * @throws FileStorageException
     *     if some errors occurred while deleting content from file
     */
    void deleteInFile(Path path, T content) throws FileStorageException;
}

