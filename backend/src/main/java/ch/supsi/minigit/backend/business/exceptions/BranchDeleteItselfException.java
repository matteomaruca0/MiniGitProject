package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals that a branch was asked to be deleted itself (the current branch).
 */
public class BranchDeleteItselfException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "branch.error.deleteItself";

    public BranchDeleteItselfException(final String branchName) {
        super(MESSAGE_KEY, branchName);
    }
}
