package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

/**
 * A repository command of the requirements whose execution is not implemented yet.
 * It is registered anyway, so that its syntax, the open repository and its arguments are already checked;
 * replace it with the real command in the {@link ch.supsi.minigit.backend.business.interpreter.CommandRegistry}.
 */
public class NotImplementedCommand extends RepositoryCommand {

    public NotImplementedCommand(String name) {
        super(name);
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        throw new UnsupportedOperationException("The command " + this.getName() + " is not implemented yet");
        //return "The command " + this.getName() + " is not implemented yet";
    }
}
