package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

// help: the client shows the help (HelpModel), like the help menu of the GUI:
// the GUI in its help dialog, the CLI on the terminal
public class HelpCommand implements InterpreterCommand {

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public boolean requiresRepository() {
        return false;
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return List.of("get.help");
    }
}
