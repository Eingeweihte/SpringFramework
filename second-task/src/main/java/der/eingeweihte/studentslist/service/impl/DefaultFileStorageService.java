package der.eingeweihte.studentslist.service.impl;

import der.eingeweihte.studentslist.data.Student;
import der.eingeweihte.studentslist.exception.FileStorageException;
import der.eingeweihte.studentslist.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.UUID;

@Service
@Slf4j
public class DefaultFileStorageService implements FileStorageService<HashMap<UUID, Student>>
{
    @Override
    public void writeToFile(Path path, HashMap<UUID, Student> content)
    {
        try
        {
            Path parent;
            if ((parent = path.getParent()) != null)
            {
                Files.createDirectories(parent);
            }
        }
        catch (IOException | SecurityException exception)
        {
            log.error("Error occurred while creating directories: {}", exception.getMessage());
            log.debug("Error occurred while creating directories [{}] ", path, exception);

            throw new FileStorageException(exception);
        }

        try
        (
            var fileOutputStream = new FileOutputStream(path.toFile());
            var objectOutputStream = new ObjectOutputStream(fileOutputStream)
        )
        {
            objectOutputStream.writeObject(content);
        }
        catch (IOException exception)
        {
            log.error("Error occurred while writing to file: {}", exception.getMessage());
            log.debug("Error occurred while writing to file [{}] ", path, exception);

            throw new FileStorageException(exception);
        }
    }

    @SuppressWarnings("unchecked")  // Unchecked cast: 'Object' to 'HashMap<UUID, Student>'
    @Override
    public HashMap<UUID, Student> readFromFile(Path path)
    {
        try
        (
            var fileInputStream = new FileInputStream(path.toFile());
            var objectInputStream = new ObjectInputStream(fileInputStream);
        )
        {
            return (HashMap<UUID, Student>) objectInputStream.readObject();
        }
        catch (IOException | ClassNotFoundException exception)
        {
            log.error("Error occurred while reading from file: {}", exception.getMessage());
            log.debug("Error occurred while reading from file [{}] ", path, exception);

            throw new FileStorageException(exception);
        }
    }

    /**
     * Updating is not supported
     *
     * @throws UnsupportedOperationException
     *         Always
     */
    @Override
    public void updateInFile(
        Path path,
        HashMap<UUID, Student> replaceableContent,
        HashMap<UUID, Student> newContent
    ) throws UnsupportedOperationException
    {
        throw new UnsupportedOperationException("Updating is not supported");
    }

    /**
     * Deleting is not supported
     *
     * @throws UnsupportedOperationException
     *         Always
     */
    @Override
    public void deleteInFile(Path path, HashMap<UUID, Student> content) throws UnsupportedOperationException
    {
        throw new UnsupportedOperationException("Deleting is not supported");
    }
}
