package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

public class MergeIntoItselfException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "branch.error.mergeIntoItself";

    public MergeIntoItselfException(final String branchName) {
        super(MESSAGE_KEY, branchName);
    }
}
