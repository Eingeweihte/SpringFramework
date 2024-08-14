package der.eingeweihte.studentslist.logging;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileUtil;

import java.io.File;

/**
 * This appender prevent to create empty log-files in case of
 * {@code spring.profiles.active} do not contain {@code fileLogging} profile
 * (and {@code fileLogging} is not default)
 *
 * @see <a href="https://stackoverflow.com/questions/18910869/logback-do-not-create-empty-log-files-at-startup">stackoverflow problem</a>
 */
public class LazyFileAppender<E> extends FileAppender<E>
{
    @Override
    public void openFile(String filename)
    {
        streamWriteLock.lock();
        try
        {
            File file = new File(filename);
            boolean result = FileUtil.createMissingParentDirectories(file);
            if (!result)
            {
                addError("Failed to create parent directories for [" + file.getAbsolutePath() + "]");
            }

            var lazyFos = new LazyFileOutputStream(file, append);
            setOutputStream(lazyFos);
        }
        finally
        {
            streamWriteLock.unlock();
        }
    }
}
