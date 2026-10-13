package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals that a file does not exist in the current branch.
 * <p>
 * Not to be confused with {@link java.io.FileNotFoundException}, which is about the file system.
 */
public class FileNotFoundException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "file.error.notFound";

    public FileNotFoundException(final String fileName) {
        super(MESSAGE_KEY, fileName);
    }
}
