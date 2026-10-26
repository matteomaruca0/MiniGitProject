package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals that a file with the same name already exists in the current branch.
 */
public class FileAlreadyExistsException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "file.error.alreadyExists";

    public FileAlreadyExistsException(final String fileName) {
        super(MESSAGE_KEY, fileName);
    }
}
