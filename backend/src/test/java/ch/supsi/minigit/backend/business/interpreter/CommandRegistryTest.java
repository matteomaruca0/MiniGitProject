package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.application.BackendDiModule;
import ch.supsi.minigit.backend.business.interpreter.command.ClearCommand;
import ch.supsi.minigit.backend.business.interpreter.command.NotImplementedCommand;
import com.google.inject.Guice;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CommandRegistryTest {

    // the registry with the commands of the requirements, wired as in the application
    private static CommandRegistryInterface requiredCommands() {
        return Guice.createInjector(new BackendDiModule()).getInstance(CommandRegistryInterface.class);
    }

    @Test
    void everyCommandOfTheRequirementsIsRegistered() {
        // every synopsis is offered by at least one client
        Set<CommandSynopsis> offered = new HashSet<>(requiredCommands().getSynopses());

        assertEquals(Set.of(CommandSynopsis.values()), offered);
    }

    @Test
    void theCliOffersEveryCommand() {
        // in the order of the requirements
        assertEquals(List.of(CommandSynopsis.values()), requiredCommands().getSynopses());
    }

    @Test
    void allTheSynopsesDoNotDependOnTheClient() {
        // e.g. for help, which shows also the commands for the CLI only in the GUI
        assertEquals(List.of(CommandSynopsis.values()), requiredCommands().getSynopses());
    }

    @Test
    void commandsAreFoundByName() {
        CommandRegistry registry = new CommandRegistry();
        ClearCommand clear = new ClearCommand();
        registry.register(clear);

        assertEquals(clear, registry.get("clear").orElseThrow());
        assertTrue(registry.get("h").isEmpty());
    }

    @Test
    void aCommandCannotBeRegisteredTwice() {
        CommandRegistry registry = new CommandRegistry();
        registry.register(new NotImplementedCommand("touch"));

        assertThrows(IllegalArgumentException.class, () -> registry.register(new NotImplementedCommand("touch")));
    }

    @Test
    void aCommandWithoutSynopsisCannotBeRegistered() {
        assertThrows(IllegalArgumentException.class, () -> new CommandRegistry().register(new NotImplementedCommand("push")));
    }
}
