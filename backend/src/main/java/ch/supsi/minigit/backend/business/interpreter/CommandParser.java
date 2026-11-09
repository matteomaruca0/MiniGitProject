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
public class CommandParser implements CommandParserInterface {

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

        //Prende il nome del comando e controlla tutti i suoi possibili parametri e li ritorna
        String command = words.getFirst();
        List<CommandSynopsis> synopses = CommandSynopsis.of(command).stream()
                .filter(availableSynopses::contains)
                .toList();
        if (synopses.isEmpty()) {
            throw new CommandNotFoundException(command);
        }

        // Prende tutti i parametri del comando inserito
        List<String> parameters = words.subList(1, words.size());
        // prende tutti i possibili parametri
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

        //qui dopo aver diviso i suoi argomenti e flag, verifica che ci siano tutti i flag richiesti
        boolean requiredFlagsGiven = synopsis.getFlags().stream()
                .filter(CommandSynopsis.Flag::required)
                .allMatch(flag -> flags.containsKey(flag.name()));

        if (!requiredFlagsGiven) {
            return Optional.empty();
        }

        //ritorna il comando parsato composto da comando + flag + argomenti
        return Optional.of(new ParsedCommand(synopsis, flags, arguments));
    }
}
