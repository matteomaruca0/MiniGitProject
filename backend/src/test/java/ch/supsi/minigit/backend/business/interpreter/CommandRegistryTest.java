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

    private static CommandRegistryInterface requiredCommands() {
        return Guice.createInjector(new BackendDiModule()).getInstance(CommandRegistryInterface.class);
    }

    @Test
    void everyCommandOfTheRequirementsIsRegistered() {
        Set<CommandSynopsis> offered = new HashSet<>(requiredCommands().getSynopses());

        assertEquals(Set.of(CommandSynopsis.values()), offered);
    }

    @Test
    void theCliOffersEveryCommand() {
        assertEquals(List.of(CommandSynopsis.values()), requiredCommands().getSynopses());
    }

    @Test
    void allTheSynopsesDoNotDependOnTheClient() {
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
