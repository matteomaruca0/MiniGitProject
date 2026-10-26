package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.exceptions.InvalidNameException;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

/**
 * A command that works on the open repository: every command except the general purpose ones ({@code clear}, {@code help}
 * and {@code about}) and {@code preferences}.
 * Without an open repository it is not executed (Q&A 7: the clients start without one).
 */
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

    // the arguments are names of files or branches, which cannot be blank (Q&A 12: every artifact has a name), e.g. touch ""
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
