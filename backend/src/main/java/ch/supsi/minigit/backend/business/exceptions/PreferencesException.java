package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

public class PreferencesException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    public PreferencesException(final String messageKey, final Object... messageArguments) {
        super(messageKey, messageArguments);
    }

    public PreferencesException(final String messageKey, final Throwable cause, final Object... messageArguments) {
        super(messageKey, cause, messageArguments);
    }
}
