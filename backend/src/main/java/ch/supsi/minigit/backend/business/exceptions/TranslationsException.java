package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals that the translations of a language cannot be loaded.
 * <p>
 * It is not a {@link MiniGitException}: its message is a plain text for the developers,
 * because it cannot be translated when the translations are not available.
 */
public class TranslationsException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public TranslationsException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
