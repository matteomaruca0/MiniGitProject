package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals that the command of a command line (GUI command line or CLI) does not exist, e.g. {@code push}.
 */
public class CommandNotFoundException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "command.error.notFound";

    public CommandNotFoundException(final String command) {
        super(MESSAGE_KEY, command);
    }
}
