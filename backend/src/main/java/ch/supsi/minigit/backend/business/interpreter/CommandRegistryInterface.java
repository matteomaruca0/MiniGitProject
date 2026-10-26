package ch.supsi.minigit.backend.business.interpreter;

import java.util.List;
import java.util.Optional;

/**
 * The commands known by the {@link CommandHandler}, by name, for both the GUI and the CLI.
 */
public interface CommandRegistryInterface {

    /**
     * @throws IllegalArgumentException if the command has no synopsis or a command with the same name is already registered
     */
    void register(InterpreterCommand command);

    Optional<InterpreterCommand> get(String name);

    // the synopses of all the registered commands, also the ones for the CLI only, in the order of the commands (e.g. for help)
    List<CommandSynopsis> getSynopses();

    // the synopses of the registered commands offered by the client, in the order of the commands
    List<CommandSynopsis> getSynopses(Client client);
}
