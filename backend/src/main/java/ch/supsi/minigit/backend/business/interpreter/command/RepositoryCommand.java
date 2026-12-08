package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.exceptions.InvalidNameException;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

public abstract class RepositoryCommand implements InterpreterCommand {

    private final String name;

    protected RepositoryCommand(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public boolean requiresRepository() {
        return true;
    }

    @Override
    public void validate(ParsedCommand command) {
        command.arguments().stream()
                .filter(String::isBlank)
                .findFirst()
                .ifPresent(name -> {
                    throw new InvalidNameException(name);
                });
    }
}
