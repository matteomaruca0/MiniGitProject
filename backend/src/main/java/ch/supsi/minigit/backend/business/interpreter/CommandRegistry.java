package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.interpreter.command.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

    // in the order of the requirements
    private void registerRequiredCommands() {
        this.register(new TouchCommand());
        this.register(new RmCommand());
        this.register(new LsCommand());
        this.register(new CatCommand());

        // TODO: replace each NotImplementedCommand with the real command when it is implemented
        this.register(new NotImplementedCommand("commit"));

        this.register(new BranchCommand());

//        List.of("checkout", "merge")
//                .forEach(name -> this.register(new NotImplementedCommand(name)));
        this.register(new CheckoutCommand());
        this.register(new MergeCommand());

        //TODO refactor beacuse will be not a VCS command but only a menu choose in the frontend
        this.register(new ClearCommand());
        this.register(new HelpCommand());
        this.register(new AboutCommand());
        this.register(new PreferencesCommand());
        this.register(new QuitCommand());
    }
}
