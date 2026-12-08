package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

public class TranslationsException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public TranslationsException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
