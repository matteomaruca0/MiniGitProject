package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals that a commit was requested, but the files have no changes since the last commit.
 */
public class NothingToCommitException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "commit.error.nothingToCommit";

    public NothingToCommitException() {
        super(MESSAGE_KEY);
    }
}
