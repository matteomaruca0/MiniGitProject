package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals that a branch with the same name already exists in the repository.
 */
public class BranchAlreadyExistsException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "branch.error.alreadyExists";

    public BranchAlreadyExistsException(final String branchName) {
        super(MESSAGE_KEY, branchName);
    }
}
