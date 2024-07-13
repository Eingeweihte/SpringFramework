package org.example.storage;

import java.nio.file.Path;
import java.util.List;

public interface FileStorageService
{
    void writeToFile(Path path, String content);

    List<String> readFromFile(Path path);

    void updateInFile(Path path, String replaceableContent, String newContent);

    void deleteFile(Path path);
}
