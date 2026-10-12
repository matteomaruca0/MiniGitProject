package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals a problem with the user preferences: an unsupported value,
 * a preferences file that cannot be read or written, or a missing preferences resource.
 */
public class PreferencesException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public PreferencesException(final String message) {
        super(message);
    }

    public PreferencesException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
