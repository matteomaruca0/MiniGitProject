package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.interpreter.command.AboutCommand;
import ch.supsi.minigit.backend.business.interpreter.command.BranchCommand;
import ch.supsi.minigit.backend.business.interpreter.command.CatCommand;
import ch.supsi.minigit.backend.business.interpreter.command.ClearCommand;
import ch.supsi.minigit.backend.business.interpreter.command.HelpCommand;
import ch.supsi.minigit.backend.business.interpreter.command.LsCommand;
import ch.supsi.minigit.backend.business.interpreter.command.NotImplementedCommand;
import ch.supsi.minigit.backend.business.interpreter.command.PreferencesCommand;
import ch.supsi.minigit.backend.business.interpreter.command.QuitCommand;
import ch.supsi.minigit.backend.business.interpreter.command.RmCommand;
import ch.supsi.minigit.backend.business.interpreter.command.TouchCommand;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The commands known by the {@link CommandHandler}, by name. There is a single registry for the GUI and the CLI:
 * the commands a client does not offer (the ones for the CLI only) are filtered out by {@link #getSynopses(Client)}.
 */
public class CommandRegistry implements CommandRegistryInterface {

    private static CommandRegistry myself;

    // in the order of registration, which is the order shown by help
    private final Map<String, InterpreterCommand> commands = new LinkedHashMap<>();

    // an empty registry
    protected CommandRegistry() {}

    // the registry with the commands of the requirements
    public static CommandRegistry getInstance() {
        if (myself == null) {
            myself = new CommandRegistry();
            myself.registerRequiredCommands();
        }

        return myself;
    }

    @Override
    public void register(InterpreterCommand command) {
        if (command.getSynopses().isEmpty()) {
            throw new IllegalArgumentException("The command " + command.getName() + " has no synopsis");
        }
        if (this.commands.containsKey(command.getName())) {
            throw new IllegalArgumentException("The command " + command.getName() + " is already registered");
        }

        this.commands.put(command.getName(), command);
    }

    @Override
    public Optional<InterpreterCommand> get(String name) {
        return Optional.ofNullable(this.commands.get(name));
    }

    @Override
    public List<CommandSynopsis> getSynopses() {
        return this.commands.values().stream()
                .flatMap(command -> command.getSynopses().stream())
                .toList();
    }

    @Override
    public List<CommandSynopsis> getSynopses(Client client) {
        return this.getSynopses().stream()
                .filter(client::offers)
                .toList();
    }

    // in the order of the requirements
    private void registerRequiredCommands() {
        this.register(new TouchCommand());
        this.register(new RmCommand());
        this.register(new LsCommand());
        this.register(new CatCommand());

        // TODO: replace each NotImplementedCommand with the real command when it is implemented
        this.register(new NotImplementedCommand("commit"));

        this.register(new BranchCommand());

        List.of("checkout", "merge")
                .forEach(name -> this.register(new NotImplementedCommand(name)));

        this.register(new ClearCommand());
        this.register(new HelpCommand());
        this.register(new AboutCommand());
        this.register(new PreferencesCommand());
        this.register(new QuitCommand());
    }
}
