package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals that a branch was asked to be merged into itself (the current branch).
 */
public class MergeIntoItselfException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "branch.error.mergeIntoItself";

    public MergeIntoItselfException(final String branchName) {
        super(MESSAGE_KEY, branchName);
    }
}
