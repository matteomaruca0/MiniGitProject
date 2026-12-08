package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exceptions.MiniGitException;

import java.util.List;

public interface InterpreterCommand {

    String getName();

    default List<CommandSynopsis> getSynopses() {
        return CommandSynopsis.of(this.getName());
    }

    boolean requiresRepository();

    default void validate(ParsedCommand command) {}

    List<String> execute(ParsedCommand command);
}
