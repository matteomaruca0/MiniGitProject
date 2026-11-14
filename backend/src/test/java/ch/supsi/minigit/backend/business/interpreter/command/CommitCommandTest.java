package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import ch.supsi.minigit.backend.business.exceptions.NothingToCommitException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CommitCommandTest {

    // Verifica che un commit valido venga eseguito sui file indicati e restituisca il messaggio di successo tradotto.
    @Test
    void successfulCommit() {
        BranchBusinessInterface service = mock(BranchBusinessInterface.class);
        TranslationsBusinessInterface translations = mock(TranslationsBusinessInterface.class);
        CommitCommand command = new CommitCommand(service, translations);
        ParsedCommand parsed = new ParsedCommand(
                CommandSynopsis.COMMIT, Map.of("-m", "initial"), List.of("a.txt", "b.txt"));
        when(translations.translate("commit.success")).thenReturn("Commit completed");

        assertEquals(List.of("Commit completed"), command.execute(parsed));
        verify(service).commit("initial", List.of("a.txt", "b.txt"));
        verify(translations).translate("commit.success");
    }

    // Verifica che l'eccezione del servizio venga propagata senza essere catturata o tradotta dal comando.
    @Test
    void commitErrors() {
        BranchBusinessInterface service = mock(BranchBusinessInterface.class);
        CommitCommand command = new CommitCommand(service, mock(TranslationsBusinessInterface.class));
        ParsedCommand parsed = new ParsedCommand(
                CommandSynopsis.COMMIT, Map.of("-m", "initial"), List.of("missing.txt"));
        NothingToCommitException exception = new NothingToCommitException();
        doThrow(exception).when(service).commit("initial", List.of("missing.txt"));
        assertThrows(NothingToCommitException.class, () -> command.execute(parsed));
    }
}
