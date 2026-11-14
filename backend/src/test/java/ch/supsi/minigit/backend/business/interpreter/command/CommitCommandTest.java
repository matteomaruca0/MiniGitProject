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
import static org.mockito.Mockito.*;

class CommitCommandTest {

    //verifica che la traduzione sia stata chiamata dopo il commit corretto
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

    //verifica che la traduzione sia stata chiamata dopo il commit fallito
    @Test
    void commitErrors() {
        BranchBusinessInterface service = mock(BranchBusinessInterface.class);
        TranslationsBusinessInterface translations = mock(TranslationsBusinessInterface.class);
        CommitCommand command = new CommitCommand(service, translations);
        ParsedCommand parsed = new ParsedCommand(
                CommandSynopsis.COMMIT, Map.of("-m", "initial"), List.of("missing.txt"));
        NothingToCommitException exception = new NothingToCommitException();
        doThrow(exception).when(service).commit("initial", List.of("missing.txt"));
        when(translations.translate(exception)).thenReturn("nothing");

        assertEquals(List.of("nothing"), command.execute(parsed));
        verify(translations).translate(exception);
    }
}
