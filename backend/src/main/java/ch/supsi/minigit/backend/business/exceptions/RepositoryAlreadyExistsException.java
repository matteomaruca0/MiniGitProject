package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals that a repository is already saved with the chosen name ("save as"): the client asks the user to overwrite it.
 */
public class RepositoryAlreadyExistsException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "repository.error.alreadyExists";

    public RepositoryAlreadyExistsException(final String repositoryName) {
        super(MESSAGE_KEY, repositoryName);
    }
}
