package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandRegistry;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

// help: shows the synopses of the commands offered by the client, one per line (they are never translated)
public class HelpCommand implements InterpreterCommand {

    private final CommandRegistry registry;

    public HelpCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public boolean requiresRepository() {
        return false;
    }

    @Override
    public CommandResult execute(ParsedCommand command, Client client) {
        return CommandResult.of(this.registry.getSynopses(client).stream()
                .map(CommandSynopsis::toString)
                .toList());
    }
}
