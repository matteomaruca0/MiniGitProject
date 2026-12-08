package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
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
    private BranchCommand command;

    @BeforeEach
    void setUp() {
        this.branchService = mock(BranchBusinessInterface.class);
        this.command = new BranchCommand(this.branchService);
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
        ParsedCommand parsed = new ParsedCommand(CommandSynopsis.BRANCH_STATUS, Map.of(), List.of());

        List<String> result = this.command.execute(parsed);

        assertEquals(List.of("Added add.txt", "Modified mod.txt", "Deleted del.txt"), result);
        verify(this.branchService).addedFiles();
        verify(this.branchService).modifiedFiles();
        verify(this.branchService).deletedFiles();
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
    void executeBranchDeleteThrowsUnsupportedOperation() {
        ParsedCommand parsed = new ParsedCommand(CommandSynopsis.BRANCH_DELETE, Map.of(), List.of("dev"));

        assertThrows(UnsupportedOperationException.class, () -> this.command.execute(parsed));
    }
}
