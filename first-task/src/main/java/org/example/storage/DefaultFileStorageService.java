package org.example.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class DefaultFileStorageService implements FileStorageService
{
    private static final Logger log = LoggerFactory.getLogger(DefaultFileStorageService.class);

    /**
     * @param path
     *        local path to file
     * @param content
     *        text content these would be written
     *
     * @throws FileStorageException
     *         if creating directories or writing to file cause error
     */
    @Override
    public void writeToFile(Path path, String content)
    {
        try
        {
            Path parent;
            if ((parent = path.getParent()) != null)
            {
                Files.createDirectories(parent);
            }
        }
        catch (IOException | SecurityException e)
        {
            log.error("Error occurred while creating directories: {}", e.getMessage());
            throw new FileStorageException(e);
        }

        try
        (
            var writer = new BufferedWriter(new FileWriter(path.toString()))
        )
        {
            writer.write(content);
        }
        catch (IOException e)
        {
            log.error("Error occurred while writing to file: {}", e.getMessage());
            throw new FileStorageException(e);
        }
    }

    /**
     * @param path
     *        local classpath to file
     * @return if success - {@link List} of {@link String}'s which are contained the file;
     *         if some error occurred - immutable, empty {@link List}
     */
    @Override
    public List<String> readFromFile(Path path)
    {
        try
        {
            return List.of(
                new ClassPathResource(path.toString())
                    .getContentAsString(Charset.defaultCharset())
                    .split(System.lineSeparator())
            );
        }
        catch (IOException e)
        {
            log.error("Error occurred while reading from file: {}", e.getMessage());
            return List.of();
        }
    }

    /**
     * Updating is not supported
     *
     * @throws UnsupportedOperationException
     *         Always
     */
    @Override
    public void updateInFile(Path path, String replaceableContent, String newContent)
    {
        throw new UnsupportedOperationException("Updating is not supported.");
    }

    /**
     * Deleting is not supported
     *
     * @throws UnsupportedOperationException
     *         Always
     */
    @Override
    public void deleteFile(Path path)
    {
        throw new UnsupportedOperationException("Deleting is not supported.");
    }
}
