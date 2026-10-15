package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exceptions.CommandNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.CommandSyntaxException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Parses the command lines of the GUI command line and of the CLI.
 * <p>
 * A command line is split by whitespace, but a string between double quotes is kept together
 * ({@code commit -m "my message" a.txt}). A word starting with {@code -} is a flag, the other words are arguments.
 * Flags can also follow the arguments ({@code ls a.txt -l}).
 */
public class CommandParser {

    // only double quotes: an apostrophe is a normal character (touch l'indice.txt)
    private static final char QUOTE = '"';

    private static final String FLAG_PREFIX = "-";

    private static CommandParser myself;

    protected CommandParser() {}

    public static CommandParser getInstance() {
        if (myself == null) {
            myself = new CommandParser();
        }

        return myself;
    }

    /**
     * Parses a command line, knowing all the commands.
     *
     * @return the parsed command, empty if the command line is blank
     * @throws CommandNotFoundException if the command does not exist
     * @throws CommandSyntaxException   if a quote is not closed or the command line does not follow any synopsis of its command
     */
    public Optional<ParsedCommand> parse(String commandLine) {
        return this.parse(commandLine, EnumSet.allOf(CommandSynopsis.class));
    }

    /**
     * Parses a command line, knowing only the given synopses: the other commands are not found,
     * also when their syntax is wrong (e.g. {@code ls} in the GUI).
     *
     * @return the parsed command, empty if the command line is blank
     * @throws CommandNotFoundException if the command does not exist or is not available
     * @throws CommandSyntaxException   if a quote is not closed or the command line does not follow any synopsis of its command
     */
    public Optional<ParsedCommand> parse(String commandLine, Collection<CommandSynopsis> availableSynopses) {
        List<String> words = split(commandLine);
        if (words.isEmpty()) {
            return Optional.empty();
        }

        String command = words.getFirst();
        List<CommandSynopsis> synopses = CommandSynopsis.of(command).stream()
                .filter(availableSynopses::contains)
                .toList();
        if (synopses.isEmpty()) {
            throw new CommandNotFoundException(command);
        }

        // e.g. checkout -b dev has the flags of checkout -b BRANCH but not of checkout BRANCH
        List<String> parameters = words.subList(1, words.size());
        List<ParsedCommand> withRightFlags = synopses.stream()
                .map(synopsis -> readFlags(synopsis, parameters))
                .flatMap(Optional::stream)
                .toList();

        for (ParsedCommand parsedCommand : withRightFlags) {
            if (parsedCommand.synopsis().acceptsArguments(parsedCommand.arguments().size())) {
                return Optional.of(parsedCommand);
            }
        }

        // the usage shows the synopses the user was closest to (branch -d shows only branch -d BRANCH), all of them if none
        List<CommandSynopsis> usage = withRightFlags.isEmpty()
                ? synopses
                : withRightFlags.stream().map(ParsedCommand::synopsis).toList();

        throw CommandSyntaxException.usage(usage.stream().map(CommandSynopsis::toString).toList());
    }

    // splits the command line by whitespace, keeping the quoted strings together: a"b c"d is the single word ab cd
    private static List<String> split(String commandLine) {
        List<String> words = new ArrayList<>();
        StringBuilder word = new StringBuilder();

        // "" is an empty word, so whether there is a word cannot be told from its length
        boolean inWord = false;
        boolean inQuotes = false;

        for (char character : commandLine.toCharArray()) {
            if (character == QUOTE) {
                inQuotes = !inQuotes;
                inWord = true;
            } else if (Character.isWhitespace(character) && !inQuotes) {
                if (inWord) {
                    words.add(word.toString());
                    word.setLength(0);
                    inWord = false;
                }
            } else {
                word.append(character);
                inWord = true;
            }
        }

        if (inQuotes) {
            throw CommandSyntaxException.unterminatedQuote();
        }
        if (inWord) {
            words.add(word.toString());
        }

        return words;
    }

    // splits the parameters into flags and arguments if the flags follow the synopsis, empty otherwise;
    // the number of arguments is not checked yet
    private static Optional<ParsedCommand> readFlags(CommandSynopsis synopsis, List<String> parameters) {
        Map<String, String> flags = new HashMap<>();
        List<String> arguments = new ArrayList<>();

        Iterator<String> words = parameters.iterator();
        while (words.hasNext()) {
            String word = words.next();

            if (!word.startsWith(FLAG_PREFIX)) {
                arguments.add(word);
                continue;
            }

            // unknown and repeated flags do not follow the synopsis
            Optional<CommandSynopsis.Flag> flag = synopsis.getFlag(word);
            if (flag.isEmpty() || flags.containsKey(word)) {
                return Optional.empty();
            }

            if (!flag.get().hasValue()) {
                flags.put(word, "");
            } else if (words.hasNext()) {
                // the value is the next word, even if it starts with - (commit -m -wip a.txt)
                flags.put(word, words.next());
            } else {
                return Optional.empty();
            }
        }

        boolean requiredFlagsGiven = synopsis.getFlags().stream()
                .filter(CommandSynopsis.Flag::required)
                .allMatch(flag -> flags.containsKey(flag.name()));

        if (!requiredFlagsGiven) {
            return Optional.empty();
        }

        return Optional.of(new ParsedCommand(synopsis, flags, arguments));
    }
}
