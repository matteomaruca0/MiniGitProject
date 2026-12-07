package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FeedbackType;
import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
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

    // the name of the branch is an argument of the translation, not appended to it
    @Test
    void theFeedbackSaysThatTheNewBranchHasBeenCreatedAndCheckedOut() {
        when(this.branchService.newBranch("dev")).thenReturn("branch.new");
        when(this.branchService.checkout("dev")).thenReturn("branch.checkout");
        when(this.translationModel.translate("branch.new", "dev")).thenReturn("created dev");
        when(this.translationModel.translate("branch.checkout", "dev")).thenReturn("switched to dev");

        FeedbackDTO result = this.controller.checkoutNewBranch("dev");

        assertEquals(new FeedbackDTO(List.of("created dev", "switched to dev"), FeedbackType.INFO), result);
    }

    @Test
    void anInvalidBranchNameIsTheFeedbackInsteadOfBeingThrown() {
        InvalidNameException exception = new InvalidNameException(" ");
        when(this.branchService.newBranch(" ")).thenThrow(exception);
        when(this.translationModel.translate(exception)).thenReturn("invalid name");

        FeedbackDTO result = this.controller.checkoutNewBranch(" ");

        assertEquals(new FeedbackDTO(List.of("invalid name"), FeedbackType.ERROR), result);
        verify(this.branchService, never()).checkout(anyString());
    }

    @Test
    void theFeedbackSaysWhichBranchHasBeenCheckedOut() {
        when(this.branchService.checkout("dev")).thenReturn("branch.checkout");
        when(this.translationModel.translate("branch.checkout", "dev")).thenReturn("switched to dev");

        assertEquals(new FeedbackDTO(List.of("switched to dev"), FeedbackType.INFO), this.controller.checkoutBranch("dev"));
    }

    @Test
    void aMissingBranchIsTheFeedbackInsteadOfBeingThrown() {
        BranchNotFoundException exception = new BranchNotFoundException("dev");
        when(this.branchService.checkout("dev")).thenThrow(exception);
        when(this.translationModel.translate(exception)).thenReturn("not found");

        assertEquals(new FeedbackDTO(List.of("not found"), FeedbackType.ERROR), this.controller.checkoutBranch("dev"));
    }
}
