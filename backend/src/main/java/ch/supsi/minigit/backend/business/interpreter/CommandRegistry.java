package ch.supsi.minigit.backend.business.interpreter;

import com.google.inject.Inject;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class CommandRegistry implements CommandRegistryInterface {

    // in the order of registration, which is the order shown by help
    private final Map<String, InterpreterCommand> commands = new LinkedHashMap<>();

    // an empty registry
    protected CommandRegistry() {}

    // the registry with the commands of the requirements, in the order they are bound in BackendDiModule:
    // the order of the requirements, then the menu of the CLI
    @Inject
    protected CommandRegistry(Set<InterpreterCommand> commands) {
        commands.forEach(this::register);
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

}
