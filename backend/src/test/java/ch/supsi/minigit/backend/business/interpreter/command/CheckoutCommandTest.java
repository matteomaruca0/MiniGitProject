package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    // the name of the branch is an argument of the translation, not appended to it
    @Test
    void checkoutSaysWhichBranchIsTheCurrentOne() {
        BranchBusinessInterface service = mock(BranchBusinessInterface.class);
        TranslationsBusinessInterface translations = mock(TranslationsBusinessInterface.class);
        when(service.checkout("dev")).thenReturn("branch.checkout");
        when(translations.translate("branch.checkout", "dev")).thenReturn("switched to dev");
        CheckoutCommand command = new CheckoutCommand(service, translations);

        assertEquals(List.of("switched to dev"),
                command.execute(new ParsedCommand(CommandSynopsis.CHECKOUT, Map.of(), List.of("dev"))));
    }

    @Test
    void checkoutNewBranchSaysThatTheBranchIsCreatedAndCurrent() {
        BranchBusinessInterface service = mock(BranchBusinessInterface.class);
        TranslationsBusinessInterface translations = mock(TranslationsBusinessInterface.class);
        when(service.newBranch("dev")).thenReturn("branch.new");
        when(service.checkout("dev")).thenReturn("branch.checkout");
        when(translations.translate("branch.new", "dev")).thenReturn("created dev");
        when(translations.translate("branch.checkout", "dev")).thenReturn("switched to dev");
        CheckoutCommand command = new CheckoutCommand(service, translations);

        assertEquals(List.of("created dev", "switched to dev"),
                command.execute(new ParsedCommand(CommandSynopsis.CHECKOUT_NEW_BRANCH, Map.of(), List.of("dev"))));
    }
}
