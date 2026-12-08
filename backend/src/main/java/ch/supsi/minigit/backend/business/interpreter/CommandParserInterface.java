package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exceptions.CommandNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.CommandSyntaxException;

import java.util.Collection;
import java.util.Optional;

public interface CommandParserInterface {

    Optional<ParsedCommand> parse(String commandLine);

    Optional<ParsedCommand> parse(String commandLine, Collection<CommandSynopsis> availableSynopses);
}
