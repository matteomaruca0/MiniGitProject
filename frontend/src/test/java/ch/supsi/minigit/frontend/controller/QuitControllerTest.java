package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.List;

import static org.mockito.Mockito.*;

class QuitControllerTest {

    // the model and the views are mocked: the controller is tested alone
    private MiniGitModel model;

    private DialogView quitView;

    private DataView view;

    private QuitController controller;

    @BeforeEach
    void setUp() {
        this.model = mock(MiniGitModel.class);
        this.quitView = mock(DialogView.class);
        this.view = mock(DataView.class);

        this.controller = new QuitController(this.model);
        this.controller.initialize(this.quitView, List.of(this.view));
    }

    @Test
    void withoutUnsavedChangesTheApplicationQuitsAtOnce() {
        when(this.model.hasUnsavedChanges()).thenReturn(false);

        this.controller.quit();

        InOrder inOrder = inOrder(this.model, this.view);
        inOrder.verify(this.model).quit();
        inOrder.verify(this.view).update();
        verify(this.quitView, never()).show();
    }

    @Test
    void withUnsavedChangesTheUserIsAskedFirst() {
        when(this.model.hasUnsavedChanges()).thenReturn(true);

        this.controller.quit();

        verify(this.quitView).show();
        verify(this.model, never()).quit();
        verifyNoInteractions(this.view);
    }

    @Test
    void theConfirmationQuitsWithoutSaving() {
        this.controller.confirmQuit();

        InOrder inOrder = inOrder(this.model, this.quitView, this.view);
        inOrder.verify(this.model).quit();
        inOrder.verify(this.quitView).close();
        inOrder.verify(this.view).update();
        verify(this.model, never()).saveRepository(org.mockito.ArgumentMatchers.anyString());
    }
}
