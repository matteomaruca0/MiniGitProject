package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

// quit: the client quits, like the quit menu and the close button of the GUI;
// with unsaved changes it first asks the user to quit without saving: the GUI in a dialog, the CLI on the terminal
public class QuitCommand implements InterpreterCommand {

    @Override
    public String getName() {
        return "quit";
    }

    @Override
    public boolean requiresRepository() {
        return false;
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return List.of("quit");
    }
}
