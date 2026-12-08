package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

public class RepositoryNeverSavedException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "repository.error.neverSaved";

    public RepositoryNeverSavedException() {
        super(MESSAGE_KEY);
    }
}
