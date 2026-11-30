package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;
import ch.supsi.minigit.backend.business.exceptions.InvalidNameException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class BranchControllerTest {

    private BranchBusinessInterface branchService;
    private TranslationsBusinessInterface translationModel;
    private BranchController controller;

    @BeforeEach
    void setUp() {
        this.branchService = mock(BranchBusinessInterface.class);
        this.translationModel = mock(TranslationsBusinessInterface.class);
        this.controller = new BranchController(this.branchService, this.translationModel);
    }

    @Test
    void listBranchesDelegatesToService() {
        when(this.branchService.listBranches()).thenReturn(List.of("* main", "dev"));

        List<String> result = this.controller.listBranches();

        assertEquals(List.of("* main", "dev"), result);
        verify(this.branchService).listBranches();
    }

    @Test
    void branchStatusDelegatesToService() {
        BranchStatusDTO status = new BranchStatusDTO(List.of("a.txt"), List.of("b.txt"), List.of("c.txt"));
        when(this.branchService.branchStatus()).thenReturn(status);

        BranchStatusDTO result = this.controller.branchStatus();

        assertEquals(status, result);
        verify(this.branchService).branchStatus();
    }

    @Test
    void anInvalidBranchNameIsTheFeedbackInsteadOfBeingThrown() {
        InvalidNameException exception = new InvalidNameException(" ");
        when(this.branchService.newBranch(" ")).thenThrow(exception);
        when(this.translationModel.translate(exception)).thenReturn("invalid name");

        List<String> result = this.controller.checkoutNewBranch(" ");

        assertEquals(List.of("invalid name"), result);
        verify(this.branchService, never()).checkout(anyString());
    }
}

