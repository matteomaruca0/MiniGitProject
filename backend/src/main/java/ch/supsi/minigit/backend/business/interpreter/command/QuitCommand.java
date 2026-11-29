package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

// q (CLI only): the CLI quits, like the quit menu and the close button of the GUI;
// with unsaved changes it first asks the user on the terminal to quit without saving
public class QuitCommand implements InterpreterCommand {

    @Override
    public String getName() {
        return "q";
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
