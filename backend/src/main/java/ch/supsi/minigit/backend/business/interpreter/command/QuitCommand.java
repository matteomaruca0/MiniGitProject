package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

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
