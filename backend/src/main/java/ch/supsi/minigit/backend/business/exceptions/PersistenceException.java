package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

public class PersistenceException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String SAVE_MESSAGE_KEY = "persistence.error.save";
    private static final String LOAD_MESSAGE_KEY = "persistence.error.load";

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
