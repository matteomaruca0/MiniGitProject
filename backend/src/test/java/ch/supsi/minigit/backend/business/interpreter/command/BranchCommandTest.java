package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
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
    private TranslationsBusinessInterface translationsBusinessInterface;
    private BranchCommand command;

    @BeforeEach
    void setUp() {
        this.branchService = mock(BranchBusinessInterface.class);
        this.command = new BranchCommand(this.branchService/*, this.translationsBusinessInterface*/);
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

        CommandResult result = this.command.execute(parsed, Client.CLI);

        assertEquals(List.of("* main", "dev"), result.output());
        verify(this.branchService).listBranches();
    }

    @Test
    void executeBranchStatusReturnsFormattedStatus() {
        when(this.branchService.branchStatus()).thenReturn(
                new BranchStatusDTO(List.of("add.txt"), List.of("mod.txt"), List.of("del.txt"))
        );
        ParsedCommand parsed = new ParsedCommand(CommandSynopsis.BRANCH_STATUS, Map.of(), List.of());

        CommandResult result = this.command.execute(parsed, Client.CLI);

        assertEquals(List.of("Added add.txt", "Modified mod.txt", "Deleted del.txt"), result.output());
        verify(this.branchService).branchStatus();
    }

    @Test
    void executeBranchDeleteThrowsUnsupportedOperation() {
        ParsedCommand parsed = new ParsedCommand(CommandSynopsis.BRANCH_DELETE, Map.of(), List.of("dev"));

        assertThrows(UnsupportedOperationException.class, () -> this.command.execute(parsed, Client.CLI));
    }
}

