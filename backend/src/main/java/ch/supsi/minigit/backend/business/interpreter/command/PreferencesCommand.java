package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

// p (CLI only): the CLI asks the user the new preferences with questions on the terminal and saves them,
// like the preferences menu of the GUI
public class PreferencesCommand implements InterpreterCommand {

    @Override
    public String getName() {
        return "p";
    }

    @Override
    public boolean requiresRepository() {
        return false;
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return List.of("get.preferences");
    }
}
