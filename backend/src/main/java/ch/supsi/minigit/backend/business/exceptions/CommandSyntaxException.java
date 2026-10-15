package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;
import java.util.Collection;

/**
 * Signals a command line (GUI command line or CLI) with a wrong syntax: a quote that is not closed,
 * or wrong flags or arguments, i.e. a command line that does not follow any synopsis of its command.
 */
public class CommandSyntaxException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String UNTERMINATED_QUOTE_MESSAGE_KEY = "command.error.unterminatedQuote";
    private static final String USAGE_MESSAGE_KEY = "command.error.usage";

    private static final String SYNOPSES_SEPARATOR = " | ";

    // created only through the factory methods, so that the key is always one of the translated ones
    private CommandSyntaxException(final String messageKey, final Object... messageArguments) {
        super(messageKey, messageArguments);
    }

    public static CommandSyntaxException unterminatedQuote() {
        return new CommandSyntaxException(UNTERMINATED_QUOTE_MESSAGE_KEY);
    }

    /**
     * @param synopses the synopses the user could have meant, usually one, shown to the user as
     *                 "checkout BRANCH | checkout -b BRANCH" when they are more
     */
    public static CommandSyntaxException usage(final Collection<String> synopses) {
        return new CommandSyntaxException(USAGE_MESSAGE_KEY, String.join(SYNOPSES_SEPARATOR, synopses));
    }
}
