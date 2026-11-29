package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

// h (CLI only): the CLI shows the help (HelpModel) on the terminal, like the help menu of the GUI
public class HelpCommand implements InterpreterCommand {

    @Override
    public String getName() {
        return "h";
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
