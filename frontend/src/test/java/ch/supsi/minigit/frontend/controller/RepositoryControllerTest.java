package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.view.CommitMessageView;
import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RepositoryControllerTest {

    private RepositoryEventHandler repositoryModel;
    private CommitMessageView commitMessageView;
    private DialogView saveRepoAsView;
    private RepositoryController controller;

    @BeforeEach
    void setUp() {
        this.repositoryModel = mock(RepositoryEventHandler.class);
        this.commitMessageView = mock(CommitMessageView.class);
        this.saveRepoAsView = mock(DialogView.class);
        this.controller = new RepositoryController(this.repositoryModel);
        this.controller.initialize(this.saveRepoAsView, mock(DialogView.class), this.commitMessageView, List.of());
    }

    @Test
    void requestSaveRepositoryOnlyOpensCommitDialog() {
        this.controller.requestSaveRepository();

        verify(this.commitMessageView).show(any());
        verifyNoInteractions(this.repositoryModel);
    }

    @Test
    @SuppressWarnings("unchecked")
    void confirmingSavePassesEmptyMessageToModel() {
        doAnswer(invocation -> {
            Consumer<String> callback = invocation.getArgument(0);
            callback.accept("");
            return null;
        }).when(this.commitMessageView).show(any());

        this.controller.requestSaveRepository();

        verify(this.repositoryModel).saveRepository("");
    }

    @Test
    @SuppressWarnings("unchecked")
    void cancellingSaveDoesNotCallModel() {
        doAnswer(invocation -> null).when(this.commitMessageView).show(any());

        this.controller.requestSaveRepository();

        verifyNoInteractions(this.repositoryModel);
    }

    @Test
    @SuppressWarnings("unchecked")
    void confirmingSaveAsPassesRepositoryNameAndMessage() {
        doAnswer(invocation -> {
            Consumer<String> callback = invocation.getArgument(0);
            callback.accept("initial snapshot");
            return null;
        }).when(this.commitMessageView).show(any());

        this.controller.requestSaveRepositoryAs("repository.json");

        verify(this.repositoryModel).saveRepositoryAs("repository.json", "initial snapshot");
        verify(this.saveRepoAsView).close();
    }
}
