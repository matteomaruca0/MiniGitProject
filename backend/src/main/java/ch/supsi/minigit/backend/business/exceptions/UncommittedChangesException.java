package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;
import java.util.Collection;

/**
 * Signals that the current branch has uncommitted changes (e.g. when switching branch),
 * so the operation would lose them.
 */
public class UncommittedChangesException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "commit.error.uncommittedChanges";

    /**
     * @param fileNames the files with uncommitted changes, shown to the user as "a.txt, b.txt"
     */
    public UncommittedChangesException(final Collection<String> fileNames) {
        super(MESSAGE_KEY, String.join(", ", fileNames));
    }
}
