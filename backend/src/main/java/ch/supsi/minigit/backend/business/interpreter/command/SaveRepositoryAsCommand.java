package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

// sa (CLI only): the client asks the name/path of the repository and saves it there, like "Save repository as..." of the GUI;
// a repository already saved there is replaced only if the user confirms it
public class SaveRepositoryAsCommand implements InterpreterCommand {

    @Override
    public String getName() {
        return "sa";
    }

    @Override
    public boolean requiresRepository() {
        return true;
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return List.of("save.repository.as");
    }
}
