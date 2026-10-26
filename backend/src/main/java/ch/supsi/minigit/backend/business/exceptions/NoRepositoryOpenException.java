package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals that an operation needs a repository, but no repository has been created or opened.
 */
public class NoRepositoryOpenException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "repository.error.notOpen";

    public NoRepositoryOpenException() {
        super(MESSAGE_KEY);
    }
}
