package ch.supsi.minigit.backend.business.interpreter;

import java.util.List;
import java.util.Optional;

public interface CommandRegistryInterface {

    void register(InterpreterCommand command);

    Optional<InterpreterCommand> get(String name);

    List<CommandSynopsis> getSynopses();

}
