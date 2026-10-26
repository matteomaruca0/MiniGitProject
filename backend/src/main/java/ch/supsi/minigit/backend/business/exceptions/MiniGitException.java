package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;
import java.util.Arrays;
import java.util.Objects;

/**
 * Base class of the backend domain exceptions.
 * Instead of a text, it carries the key of a message in the i18n bundles (messages_en / messages_it)
 * and its arguments (e.g. a file name), so that the message can be shown in the language of the preferences.
 */
public abstract class MiniGitException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String messageKey;
    private final Object[] messageArguments;

    protected MiniGitException(final String messageKey, final Object... messageArguments) {
        this(messageKey, null, messageArguments);
    }

    protected MiniGitException(final String messageKey, final Throwable cause, final Object... messageArguments) {
        super(buildMessage(messageKey, messageArguments), cause);
        this.messageKey = Objects.requireNonNull(messageKey, "messageKey must not be null");
        this.messageArguments = messageArguments == null ? new Object[0] : messageArguments.clone();
    }

    public String getMessageKey() {
        return this.messageKey;
    }

    public Object[] getMessageArguments() {
        return this.messageArguments.clone();
    }

    // untranslated message for logs and stack traces, e.g. "preferences.error.fileRead [/path/to/file]"
    private static String buildMessage(String messageKey, Object[] messageArguments) {
        return messageArguments == null || messageArguments.length == 0
                ? messageKey
                : messageKey + " " + Arrays.toString(messageArguments);
    }
}
