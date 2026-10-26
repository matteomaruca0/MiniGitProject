package ch.supsi.minigit.backend.business.interpreter;

import java.util.List;
import java.util.Map;

/**
 * A command line that follows one of the synopses of its command.
 *
 * @param synopsis  the synopsis followed by the command line, e.g. {@link CommandSynopsis#CHECKOUT_NEW_BRANCH}
 * @param flags     the given flags with their value, an empty value for the flags without one (e.g. {@code -l})
 * @param arguments the arguments in the order they were given, e.g. the files of {@code touch}
 */
public record ParsedCommand(CommandSynopsis synopsis, Map<String, String> flags, List<String> arguments) {

    public ParsedCommand {
        flags = Map.copyOf(flags);
        arguments = List.copyOf(arguments);
    }

    public boolean hasFlag(String name) {
        return this.flags.containsKey(name);
    }

    // the value of the flag, e.g. the message of commit -m; null if the flag was not given
    public String getFlagValue(String name) {
        return this.flags.get(name);
    }
}
