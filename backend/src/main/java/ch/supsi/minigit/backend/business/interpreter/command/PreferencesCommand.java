package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

// preferences: the client asks the user the new preferences, like the preferences dialog of the GUI, and saves them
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
    public CommandResult execute(ParsedCommand command, Client client) {
        return CommandResult.openPreferences();
    }
}
