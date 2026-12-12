package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

public class InvalidNameException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "name.error.invalid";

    public InvalidNameException(final String name) {
        super(MESSAGE_KEY, name);
    }
}
