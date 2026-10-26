package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals that a repository cannot be saved to or loaded from the persistence layer (file system or database).
 * <p>
 * Not to be confused with {@code jakarta.persistence.PersistenceException}, which can be its cause.
 */
public class PersistenceException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String SAVE_MESSAGE_KEY = "persistence.error.save";
    private static final String LOAD_MESSAGE_KEY = "persistence.error.load";

    // created only through the factory methods, so that the key is always one of the translated ones
    private PersistenceException(final String messageKey, final Throwable cause, final Object... messageArguments) {
        super(messageKey, cause, messageArguments);
    }

    public static PersistenceException saveFailed(final String repositoryName, final Throwable cause) {
        return new PersistenceException(SAVE_MESSAGE_KEY, cause, repositoryName);
    }

    public static PersistenceException loadFailed(final String repositoryName, final Throwable cause) {
        return new PersistenceException(LOAD_MESSAGE_KEY, cause, repositoryName);
    }
}
