package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

public class RepositoryAlreadyExistsException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "repository.error.alreadyExists";

    public RepositoryAlreadyExistsException(final String repositoryName) {
        super(MESSAGE_KEY, repositoryName);
    }
}
