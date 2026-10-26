package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exceptions.MiniGitException;

import java.util.List;

/**
 * A command of the GUI command line and of the CLI (command pattern), e.g. {@code touch} or {@code help}.
 * <p>
 * The {@link CommandHandler} executes a command line in this order: the {@link CommandParser} checks it against the
 * synopses of the command, then the handler checks that a repository is open if the command needs it,
 * then the command validates its arguments and is executed.
 */
public interface InterpreterCommand {

    // the name typed by the user, never translated, e.g. checkout
    String getName();

    // e.g. checkout BRANCH and checkout -b BRANCH
    default List<CommandSynopsis> getSynopses() {
        return CommandSynopsis.of(this.getName());
    }

    // true if the command works on the open repository (Q&A 7: the clients start without one)
    boolean requiresRepository();

    /**
     * Checks the values of the arguments; the parser already checked the flags and the number of arguments.
     *
     * @throws MiniGitException if an argument is not valid
     */
    default void validate(ParsedCommand command) {}

    /**
     * @param client the client the command line comes from, e.g. to show only the commands it offers
     * @return the output for the user, none after a successful command, unless it shows something
     * @throws MiniGitException if the command cannot be executed
     */
    CommandResult execute(ParsedCommand command, Client client);
}
