package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exceptions.CommandNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.CommandSyntaxException;

import java.util.Collection;
import java.util.Optional;

/**
 * Parses the command lines of the GUI command line and of the CLI against the synopses of the commands.
 */
public interface CommandParserInterface {

    /**
     * Parses a command line, knowing all the commands.
     *
     * @return the parsed command, empty if the command line is blank
     * @throws CommandNotFoundException if the command does not exist
     * @throws CommandSyntaxException   if a quote is not closed or the command line does not follow any synopsis of its command
     */
    Optional<ParsedCommand> parse(String commandLine);

    /**
     * Parses a command line, knowing only the given synopses: the other commands are not found,
     * also when their syntax is wrong (e.g. {@code ls} in the GUI).
     *
     * @return the parsed command, empty if the command line is blank
     * @throws CommandNotFoundException if the command does not exist or is not available
     * @throws CommandSyntaxException   if a quote is not closed or the command line does not follow any synopsis of its command
     */
    Optional<ParsedCommand> parse(String commandLine, Collection<CommandSynopsis> availableSynopses);
}
