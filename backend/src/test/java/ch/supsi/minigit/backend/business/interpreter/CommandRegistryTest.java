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
        Set<CommandSynopsis> offered = new HashSet<>(CommandRegistry.getInstance().getSynopses(Client.GUI));
        offered.addAll(CommandRegistry.getInstance().getSynopses(Client.CLI));

        assertEquals(Set.of(CommandSynopsis.values()), offered);
    }

    @Test
    void theGuiDoesNotOfferTheCommandsOfTheCliOnly() {
        List<CommandSynopsis> guiSynopses = CommandRegistry.getInstance().getSynopses(Client.GUI);

        assertTrue(guiSynopses.stream().noneMatch(CommandSynopsis::isCliOnly));
        assertTrue(guiSynopses.contains(CommandSynopsis.HELP));
    }

    @Test
    void theCliDoesNotOfferTheCommandsOfTheGuiOnly() {
        List<CommandSynopsis> cliSynopses = CommandRegistry.getInstance().getSynopses(Client.CLI);

        assertTrue(cliSynopses.stream().noneMatch(CommandSynopsis::isGuiOnly));
        assertTrue(cliSynopses.containsAll(List.of(CommandSynopsis.LS, CommandSynopsis.H, CommandSynopsis.P)));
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
