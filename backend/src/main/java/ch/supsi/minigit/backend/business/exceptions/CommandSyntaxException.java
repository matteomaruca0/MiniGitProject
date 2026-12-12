package ch.supsi.minigit.backend.business.exceptions;

import java.io.Serial;
import java.util.Collection;

public class CommandSyntaxException extends MiniGitException {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String UNTERMINATED_QUOTE_MESSAGE_KEY = "command.error.unterminatedQuote";
    private static final String USAGE_MESSAGE_KEY = "command.error.usage";

    private static final String SYNOPSES_SEPARATOR = " | ";

    private CommandSyntaxException(final String messageKey, final Object... messageArguments) {
        super(messageKey, messageArguments);
    }

    public static CommandSyntaxException unterminatedQuote() {
        return new CommandSyntaxException(UNTERMINATED_QUOTE_MESSAGE_KEY);
    }

    public static CommandSyntaxException usage(final Collection<String> synopses) {
        return new CommandSyntaxException(USAGE_MESSAGE_KEY, String.join(SYNOPSES_SEPARATOR, synopses));
    }
}
