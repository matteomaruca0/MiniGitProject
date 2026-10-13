package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;

/**
 * Signals that a branch does not exist in the repository (e.g. checkout or merge of an unknown branch).
 */
public class BranchNotFoundException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "branch.error.notFound";

    public BranchNotFoundException(final String branchName) {
        super(MESSAGE_KEY, branchName);
    }
}
