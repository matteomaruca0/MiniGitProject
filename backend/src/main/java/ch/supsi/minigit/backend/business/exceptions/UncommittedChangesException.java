package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;
import java.util.Collection;

public class UncommittedChangesException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String MESSAGE_KEY = "commit.error.uncommittedChanges";

    public UncommittedChangesException(final Collection<String> fileNames) {
        super(MESSAGE_KEY, String.join(", ", fileNames));
    }
}
