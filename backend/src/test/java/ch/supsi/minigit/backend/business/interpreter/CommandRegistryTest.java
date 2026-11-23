package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.interpreter.command.ClearCommand;
import ch.supsi.minigit.backend.business.interpreter.command.NotImplementedCommand;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CommandRegistryTest {

    @Test
    void everyCommandOfTheRequirementsIsRegistered() {
        // every synopsis is offered by at least one client
        Set<CommandSynopsis> offered = new HashSet<>(CommandRegistry.getInstance().getSynopses());

        assertEquals(Set.of(CommandSynopsis.values()), offered);
    }

    @Test
    void theCliOffersEveryCommand() {
        // in the order of the requirements
        assertEquals(List.of(CommandSynopsis.values()), CommandRegistry.getInstance().getSynopses());
    }

    @Test
    void allTheSynopsesDoNotDependOnTheClient() {
        // e.g. for help, which shows also the commands for the CLI only in the GUI
        assertEquals(List.of(CommandSynopsis.values()), CommandRegistry.getInstance().getSynopses());
    }

    @Test
    void commandsAreFoundByName() {
        CommandRegistry registry = new CommandRegistry();
        ClearCommand clear = new ClearCommand();
        registry.register(clear);

        assertEquals(clear, registry.get("clear").orElseThrow());
        assertTrue(registry.get("help").isEmpty());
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
