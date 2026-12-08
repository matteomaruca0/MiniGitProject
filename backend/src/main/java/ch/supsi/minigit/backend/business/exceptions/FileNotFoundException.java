package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

public class FileNotFoundException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "file.error.notFound";

    public FileNotFoundException(final String fileName) {
        super(MESSAGE_KEY, fileName);
    }
}
