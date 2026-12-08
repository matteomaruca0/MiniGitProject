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

public class CommandParser implements CommandParserInterface {

    private static final char QUOTE = '"';

    private static final String FLAG_PREFIX = "-";

    protected CommandParser() {}

    @Override
    public Optional<ParsedCommand> parse(String commandLine) {
        return this.parse(commandLine, EnumSet.allOf(CommandSynopsis.class));
    }

    @Override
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

        List<CommandSynopsis> usage = withRightFlags.isEmpty()
                ? synopses
                : withRightFlags.stream().map(ParsedCommand::synopsis).toList();

        throw CommandSyntaxException.usage(usage.stream().map(CommandSynopsis::toString).toList());
    }

    private static List<String> split(String commandLine) {
        List<String> words = new ArrayList<>();
        StringBuilder word = new StringBuilder();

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

            Optional<CommandSynopsis.Flag> flag = synopsis.getFlag(word);
            if (flag.isEmpty() || flags.containsKey(word)) {
                return Optional.empty();
            }

            if (!flag.get().hasValue()) {
                flags.put(word, "");
            } else if (words.hasNext()) {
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
