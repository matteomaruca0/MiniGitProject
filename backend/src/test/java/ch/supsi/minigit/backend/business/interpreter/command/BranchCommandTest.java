package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BranchCommandTest {

    private BranchBusinessInterface branchService;
    private TranslationsBusinessInterface translationModel;
    private BranchCommand command;

    @BeforeEach
    void setUp() {
        this.branchService = mock(BranchBusinessInterface.class);
        this.translationModel = mock(TranslationsBusinessInterface.class);
        this.command = new BranchCommand(this.branchService, this.translationModel);
    }

    @Test
    void branchCommandProperties() {
        assertEquals("branch", this.command.getName());
        assertTrue(this.command.requiresRepository());
    }

    @Test
    void executeBranchListReturnsBranches() {
        when(this.branchService.listBranches()).thenReturn(List.of("* main", "dev"));
        ParsedCommand parsed = new ParsedCommand(CommandSynopsis.BRANCH_LIST, Map.of(), List.of());

        List<String> result = this.command.execute(parsed);

        assertEquals(List.of("* main", "dev"), result);
        verify(this.branchService).listBranches();
    }

    @Test
    void executeBranchStatusReturnsFormattedStatus() {
        when(this.branchService.addedFiles()).thenReturn(List.of("add.txt"));
        when(this.branchService.modifiedFiles()).thenReturn(List.of("mod.txt"));
        when(this.branchService.deletedFiles()).thenReturn(List.of("del.txt"));
        when(this.translationModel.translate("branch.status.added", "add.txt")).thenReturn("Aggiunto add.txt");
        when(this.translationModel.translate("branch.status.modified", "mod.txt")).thenReturn("Modificato mod.txt");
        when(this.translationModel.translate("branch.status.deleted", "del.txt")).thenReturn("Eliminato del.txt");
        ParsedCommand parsed = new ParsedCommand(CommandSynopsis.BRANCH_STATUS, Map.of(), List.of());

        List<String> result = this.command.execute(parsed);

        // the labels come from the translations, never hardcoded in English
        assertEquals(List.of("Aggiunto add.txt", "Modificato mod.txt", "Eliminato del.txt"), result);
        verify(this.branchService).addedFiles();
        verify(this.branchService).modifiedFiles();
        verify(this.branchService).deletedFiles();
    }

    // without changes the output is a message, never empty (the client would show a blank line)
    @Test
    void executeBranchStatusWithoutChangesReturnsTheCleanMessage() {
        when(this.branchService.addedFiles()).thenReturn(List.of());
        when(this.branchService.modifiedFiles()).thenReturn(List.of());
        when(this.branchService.deletedFiles()).thenReturn(List.of());
        when(this.translationModel.translate("branch.status.clean")).thenReturn("Niente da committare");
        ParsedCommand parsed = new ParsedCommand(CommandSynopsis.BRANCH_STATUS, Map.of(), List.of());

        assertEquals(List.of("Niente da committare"), this.command.execute(parsed));
    }

    @Test
    void executeBranchListPropagatesRepositoryErrors() {
        when(this.branchService.listBranches()).thenThrow(new NoRepositoryOpenException());
        ParsedCommand parsed = new ParsedCommand(CommandSynopsis.BRANCH_LIST, Map.of(), List.of());

        assertThrows(NoRepositoryOpenException.class, () -> this.command.execute(parsed));
    }

    @Test
    void executeBranchStatusPropagatesRepositoryErrors() {
        when(this.branchService.addedFiles()).thenThrow(new NoRepositoryOpenException());
        ParsedCommand parsed = new ParsedCommand(CommandSynopsis.BRANCH_STATUS, Map.of(), List.of());

        assertThrows(NoRepositoryOpenException.class, () -> this.command.execute(parsed));
    }

    @Test
    void executeBranchDeleteReturnsTranslatedMessage() {
        when(this.branchService.deleteBranch("dev")).thenReturn("branch.delete");
        when(this.translationModel.translate("branch.delete", "dev")).thenReturn("Deleted the branch 'dev'");
        ParsedCommand parsed = new ParsedCommand(CommandSynopsis.BRANCH_DELETE, Map.of(), List.of("dev"));

        List<String> result = this.command.execute(parsed);

        assertEquals(List.of("Deleted the branch 'dev'"), result);
        verify(this.branchService).deleteBranch("dev");
    }
}
