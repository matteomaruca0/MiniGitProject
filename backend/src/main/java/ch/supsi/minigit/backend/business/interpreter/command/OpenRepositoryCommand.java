package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

// o (CLI only): the client asks the user which saved repository to open (Q&A 8), like "Open repository..." of the GUI:
// the CLI lists the saved repositories numbered on the terminal
public class OpenRepositoryCommand implements InterpreterCommand {

    @Override
    public String getName() {
        return "o";
    }

    @Override
    public boolean requiresRepository() {
        // Q&A 7: the clients start without a repository
        return false;
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return List.of("open.repository");
    }
}
