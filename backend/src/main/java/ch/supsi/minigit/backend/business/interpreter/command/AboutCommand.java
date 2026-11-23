package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

//TODO vedere se da tenere (Maru non la terrebbe inutile e ridondante)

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
    public List<String> execute(ParsedCommand command) {
        return List.of("get.about");
    }
}
