package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.DialogView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.mockito.Mockito.*;

class QuitControllerTest {

    // the model and the view are mocked: the controller is tested alone
    private MiniGitModel model;

    private DialogView quitView;

    private QuitController controller;

    @BeforeEach
    void setUp() {
        this.model = mock(MiniGitModel.class);
        this.quitView = mock(DialogView.class);

        this.controller = new QuitController(this.model);
        this.controller.initialize(this.quitView);
    }

    @Test
    void withoutUnsavedChangesTheApplicationQuitsAtOnce() {
        when(this.model.hasUnsavedChanges()).thenReturn(false);

        this.controller.quit();

        verify(this.model).quit();
        verify(this.quitView, never()).show();
    }

    @Test
    void withUnsavedChangesTheUserIsAskedFirst() {
        when(this.model.hasUnsavedChanges()).thenReturn(true);

        this.controller.quit();

        verify(this.quitView).show();
        verify(this.model, never()).quit();
    }

    @Test
    void theConfirmationQuitsWithoutSaving() {
        this.controller.confirmQuit();

        // the model fires the quit event: the views listening to it close the application
        InOrder inOrder = inOrder(this.model, this.quitView);
        inOrder.verify(this.model).quit();
        inOrder.verify(this.quitView).close();
        verify(this.model, never()).saveRepository();
    }
}
