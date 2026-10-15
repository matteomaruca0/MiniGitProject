package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.interpreter.command.ClearCommand;
import ch.supsi.minigit.backend.business.interpreter.command.NotImplementedCommand;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CommandRegistryTest {

    @Test
    void everyCommandOfTheRequirementsIsRegistered() {
        assertEquals(Set.of(CommandSynopsis.values()), Set.copyOf(CommandRegistry.getInstance().getSynopses(Client.CLI)));
    }

    @Test
    void theGuiDoesNotOfferLs() {
        List<CommandSynopsis> guiSynopses = CommandRegistry.getInstance().getSynopses(Client.GUI);

        assertFalse(guiSynopses.contains(CommandSynopsis.LS));
        assertEquals(CommandSynopsis.values().length - 1, guiSynopses.size());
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
