package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

// preferences: the client asks the user the new preferences and saves them:
// the GUI in its preferences dialog, the CLI with questions on the terminal
public class PreferencesCommand implements InterpreterCommand {

    @Override
    public String getName() {
        return "preferences";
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
