package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

public class NotImplementedCommand extends RepositoryCommand {

    public NotImplementedCommand(String name) {
        super(name);
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        throw new UnsupportedOperationException("The command " + this.getName() + " is not implemented yet");
    }
}
