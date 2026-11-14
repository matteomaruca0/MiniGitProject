package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CheckoutCommandTest {

    @Test
    void checkoutPropagatesBranchErrors() {
        BranchBusinessInterface service = mock(BranchBusinessInterface.class);
        CheckoutCommand command = new CheckoutCommand(service, mock(TranslationsBusinessInterface.class));
        ParsedCommand parsed = new ParsedCommand(CommandSynopsis.CHECKOUT, Map.of(), List.of("dev"));
        doThrow(new BranchNotFoundException("dev")).when(service).checkout("dev");

        assertThrows(BranchNotFoundException.class, () -> command.execute(parsed));
    }

    @Test
    void checkoutNewBranchPropagatesBranchErrors() {
        BranchBusinessInterface service = mock(BranchBusinessInterface.class);
        CheckoutCommand command = new CheckoutCommand(service, mock(TranslationsBusinessInterface.class));
        ParsedCommand parsed = new ParsedCommand(CommandSynopsis.CHECKOUT_NEW_BRANCH, Map.of(), List.of("dev"));
        doThrow(new BranchNotFoundException("dev")).when(service).newBranch("dev");

        assertThrows(BranchNotFoundException.class, () -> command.execute(parsed));
    }
}
