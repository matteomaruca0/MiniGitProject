package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

// about: the client shows the application info, like the about menu of the GUI:
// the GUI in its about dialog, the CLI on the terminal
public class AboutCommand implements InterpreterCommand {

    @Override
    public String getName() {
        return "about";
    }

    @Override
    public boolean requiresRepository() {
        return false;
    }

    @Override
    public CommandResult execute(ParsedCommand command, Client client) {
        return CommandResult.openAbout();
    }
}
