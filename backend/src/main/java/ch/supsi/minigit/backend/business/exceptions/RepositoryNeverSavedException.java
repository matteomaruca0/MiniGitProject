package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals that the open repository has never been saved, so "save" does not know where:
 * the client uses "save as" instead.
 */
public class RepositoryNeverSavedException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "repository.error.neverSaved";

    public RepositoryNeverSavedException() {
        super(MESSAGE_KEY);
    }
}
