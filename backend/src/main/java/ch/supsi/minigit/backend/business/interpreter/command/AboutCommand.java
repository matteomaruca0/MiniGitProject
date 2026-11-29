package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

//TODO vedere se da tenere (Maru non la terrebbe inutile e ridondante)

// a (CLI only): the CLI shows the application info on the terminal, like the about menu of the GUI
public class AboutCommand implements InterpreterCommand {

    @Override
    public String getName() {
        return "a";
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
