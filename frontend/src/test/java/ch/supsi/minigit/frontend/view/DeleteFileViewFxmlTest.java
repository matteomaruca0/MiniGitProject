package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.FileController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.GUI.DeleteFileViewFxml;
import ch.supsi.minigit.frontend.view.GUI.DialogFxView;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// user story 12: "Delete file" deletes the selected file, once confirmed
class DeleteFileViewFxmlTest extends BaseFxTest {

    private MiniGitModel model;

    private DialogFxView deleteFileView;

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        // @Start runs before the @BeforeEach of BaseFxTest: the application must get a new model and new controllers,
        // and the repository of the backend, shared by all the tests, must be closed as when the GUI starts (Q&A 7)
        RepositoryModel.getInstance().setCurrentRepository(null);
        setSingleton(MiniGitModel.class, null);
        setSingleton(CommandExecutionController.class, null);
        setSingleton(RepositoryController.class, null);
        setSingleton(FileController.class, null);
        this.model = MiniGitModel.getInstance();
        this.deleteFileView = DeleteFileViewFxml.getInstance();
        new MainFx().start(stage);
    }

    @AfterEach
    void closeTheDialogAndTheRepository(FxRobot robot) {
        robot.interact(this.deleteFileView::close);
        RepositoryModel.getInstance().setCurrentRepository(null);
    }

    @Test
    void deleteFileIsEnabledOnlyWhenAFileIsSelected(FxRobot robot) {
        assertTrue(robot.lookup("#deleteFileButton").queryButton().isDisabled());

        this.newRepositoryWithFiles(robot, "a.txt");

        assertFalse(robot.lookup("#deleteFileButton").queryButton().isDisabled());
    }

    @Test
    void deleteFileAsksToConfirmFirst(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt");

        robot.interact(() -> robot.lookup("#deleteFileButton").queryButton().fire());

        assertTrue(this.isAsking());
        assertEquals(List.of("a.txt"), fileManager(robot).getItems());
    }

    @Test
    void theConfirmedFileDisappearsAndTheEditorIsCleared(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt", "b.txt");
        robot.interact(() -> robot.lookup("#deleteFileButton").queryButton().fire());

        this.answer(robot, ButtonBar.ButtonData.YES);

        assertFalse(this.isAsking());
        assertEquals(List.of("a.txt"), fileManager(robot).getItems());
        assertEquals(Optional.empty(), this.model.getSelectedFile());
        assertEquals("", currentFileName(robot).getText());
        assertEquals("", textEditor(robot).getText());
        assertEquals(this.model.translate("file.deleted", "b.txt"), this.model.getFeedbackMessages().getLast());
        assertTrue(robot.lookup("#deleteFileButton").queryButton().isDisabled());
    }

    @Test
    void notConfirmedTheFileIsKept(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt");
        robot.interact(() -> robot.lookup("#deleteFileButton").queryButton().fire());

        this.answer(robot, ButtonBar.ButtonData.NO);

        assertEquals(List.of("a.txt"), fileManager(robot).getItems());
        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
    }

    @Test
    void theEditedFileIsDeletedWithItsPendingEdits(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt");
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());
        robot.interact(() -> textEditor(robot).setText("pending"));
        robot.interact(() -> robot.lookup("#deleteFileButton").queryButton().fire());

        this.answer(robot, ButtonBar.ButtonData.YES);

        assertEquals(List.of(), fileManager(robot).getItems());
        assertEquals(Optional.empty(), this.model.getEditedFile());
        assertEquals("", textEditor(robot).getText());
        assertFalse(textEditor(robot).isEditable());
    }

    // a new repository with the given files, the last one selected
    private void newRepositoryWithFiles(FxRobot robot, String... fileNames) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        for (String fileName : fileNames) {
            this.model.createFile(fileName);
        }
        executeCommand(robot, "clear");
    }

    private boolean isAsking() {
        return isShowing(this.deleteFileView);
    }

    private void answer(FxRobot robot, ButtonBar.ButtonData answer) {
        DialogPane dialogPane = (DialogPane) this.deleteFileView.getNode();
        ButtonType buttonType = dialogPane.getButtonTypes().stream()
                .filter(type -> type.getButtonData() == answer)
                .findFirst()
                .orElseThrow();
        robot.interact(() -> ((Button) dialogPane.lookupButton(buttonType)).fire());
    }

    private static Label currentFileName(FxRobot robot) {
        return robot.lookup("#currentFileName").queryAs(Label.class);
    }

    private static TextArea textEditor(FxRobot robot) {
        return robot.lookup("#fileEditor").queryAs(TextArea.class);
    }

    @SuppressWarnings("unchecked")
    private static ListView<String> fileManager(FxRobot robot) {
        return robot.lookup("#fileManagerView").queryAs(ListView.class);
    }

    private static void executeCommand(FxRobot robot, String command) {
        robot.interact(() -> {
            robot.lookup("#commandTextField").queryAs(TextField.class).setText(command);
            robot.lookup("#enterButton").queryButton().fire();
        });
    }
}
