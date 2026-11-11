package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

//TODO vedere se da tenere (Maru non la terrebbe inutile e ridondante)

// clear: clears the output area of the client
public class ClearCommand implements InterpreterCommand {

    @Override
    public String getName() {
        return "clear";
    }

    @Override
    public boolean requiresRepository() {
        return false;
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return List.of("clear");
    }
}
