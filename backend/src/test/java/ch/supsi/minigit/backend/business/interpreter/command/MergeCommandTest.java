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

class MergeCommandTest {

    @Test
    void mergePropagatesBranchErrors() {
        BranchBusinessInterface service = mock(BranchBusinessInterface.class);
        MergeCommand command = new MergeCommand(service, mock(TranslationsBusinessInterface.class));
        ParsedCommand parsed = new ParsedCommand(CommandSynopsis.MERGE, Map.of(), List.of("dev"));
        doThrow(new BranchNotFoundException("dev")).when(service).mergeBranch("dev");

        assertThrows(BranchNotFoundException.class, () -> command.execute(parsed));
    }
}
