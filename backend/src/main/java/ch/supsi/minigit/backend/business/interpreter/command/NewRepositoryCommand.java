package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

// n (CLI only): the client creates a new repository, like "New repository..." of the file menu of the GUI
public class NewRepositoryCommand implements InterpreterCommand {

    @Override
    public String getName() {
        return "n";
    }

    @Override
    public boolean requiresRepository() {
        // Q&A 7: the clients start without a repository
        return false;
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return List.of("new.repository");
    }
}
