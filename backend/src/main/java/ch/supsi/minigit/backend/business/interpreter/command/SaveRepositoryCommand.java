package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

// s (CLI only): the client saves the open repository, like "Save repository" of the GUI:
// a repository never saved is saved as (sa), the client asks its name first
public class SaveRepositoryCommand implements InterpreterCommand {

    @Override
    public String getName() {
        return "s";
    }

    @Override
    public boolean requiresRepository() {
        return true;
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return List.of("save.repository");
    }
}
