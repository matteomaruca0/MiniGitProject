package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.controller.MiniGitControllerFacade;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.FileController;
import ch.supsi.minigit.frontend.controller.QuitController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Q&A: the edits of a file are saved or discarded before leaving it (another file or repository, or quitting),
// so that no two files have pending edits at the same time
class UnsavedFileViewFxmlTest extends BaseFxTest {

    private MiniGitModel model;

    private DialogFxView unsavedFileView;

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
        setSingleton(QuitController.class, null);
        this.model = MiniGitModel.getInstance();
        this.unsavedFileView = UnsavedFileViewFxml.getInstance();
        new MainFx().start(stage);
    }

    @AfterEach
    void closeTheDialogsAndTheRepository(FxRobot robot) {
        robot.interact(() -> {
            this.unsavedFileView.close();
            QuitViewFxml.getInstance().close();
        });
        RepositoryModel.getInstance().setCurrentRepository(null);
    }

    @Test
    void switchingFileInEditModeWithoutChangesDoesNotAsk(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt", "b.txt");
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());

        robot.interact(() -> fileManager(robot).getSelectionModel().select("a.txt"));

        assertFalse(this.isAsking());
        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
        assertFalse(textEditor(robot).isEditable());
    }

    @Test
    void switchingFileWithPendingEditsAsksAndKeepsTheEditedFile(FxRobot robot) {
        this.editWithPendingEdits(robot);

        robot.interact(() -> fileManager(robot).getSelectionModel().select("a.txt"));

        assertTrue(this.isAsking());
        assertEquals("b.txt", fileManager(robot).getSelectionModel().getSelectedItem());
        assertEquals("edited", textEditor(robot).getText());
    }

    @Test
    void savingSwitchesToTheChosenFile(FxRobot robot) {
        this.editWithPendingEdits(robot);
        robot.interact(() -> fileManager(robot).getSelectionModel().select("a.txt"));

        this.answer(robot, ButtonBar.ButtonData.YES);

        assertFalse(this.isAsking());
        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
        assertEquals("a.txt", fileManager(robot).getSelectionModel().getSelectedItem());
        assertEquals("edited", MiniGitControllerFacade.getInstance().readContent("b.txt"));
        assertFalse(this.model.hasUnsavedEdits());
    }

    @Test
    void discardingSwitchesToTheChosenFile(FxRobot robot) {
        this.editWithPendingEdits(robot);
        robot.interact(() -> fileManager(robot).getSelectionModel().select("a.txt"));

        this.answer(robot, ButtonBar.ButtonData.NO);

        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
        assertEquals("", MiniGitControllerFacade.getInstance().readContent("b.txt"));
        assertFalse(this.model.hasUnsavedEdits());
    }

    @Test
    void cancellingKeepsEditingTheFile(FxRobot robot) {
        this.editWithPendingEdits(robot);
        robot.interact(() -> fileManager(robot).getSelectionModel().select("a.txt"));

        this.answer(robot, ButtonBar.ButtonData.CANCEL_CLOSE);

        assertEquals(Optional.of("b.txt"), this.model.getEditedFile());
        assertTrue(this.model.hasUnsavedEdits());
        assertTrue(textEditor(robot).isEditable());
        assertEquals("edited", textEditor(robot).getText());
    }

    @Test
    void aNewRepositoryAsksFirst(FxRobot robot) {
        this.editWithPendingEdits(robot);

        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        assertTrue(this.isAsking());

        this.answer(robot, ButtonBar.ButtonData.CANCEL_CLOSE);
        assertTrue(this.model.hasUnsavedEdits());
    }

    @Test
    void aNewFileAsksFirst(FxRobot robot) {
        this.editWithPendingEdits(robot);

        robot.interact(() -> robot.lookup("#newFileButton").queryButton().fire());

        assertTrue(this.isAsking());
    }

    @Test
    void quittingAsksFirstThenAsksToQuitWithoutSavingTheRepository(FxRobot robot) {
        this.editWithPendingEdits(robot);

        // the same quit command as the quit menu and the close button of the window
        executeCommand(robot, "quit");
        assertTrue(this.isAsking());
        assertFalse(isShowing(QuitViewFxml.getInstance()));

        // the saved file is not saved in the repository yet: the quit dialog asks
        this.answer(robot, ButtonBar.ButtonData.YES);

        assertFalse(this.model.hasUnsavedEdits());
        assertTrue(isShowing(QuitViewFxml.getInstance()));
    }

    // a new repository with the given files, the last one selected
    private void newRepositoryWithFiles(FxRobot robot, String... fileNames) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        for (String fileName : fileNames) {
            this.model.createFile(fileName);
        }
        executeCommand(robot, "clear");
    }

    // b.txt is edited and has pending edits
    private void editWithPendingEdits(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt", "b.txt");
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());
        robot.interact(() -> textEditor(robot).setText("edited"));
    }

    // the dialog is created the first time it is shown
    private boolean isAsking() {
        return this.unsavedFileView.getNode() != null && isShowing(this.unsavedFileView);
    }

    private void answer(FxRobot robot, ButtonBar.ButtonData answer) {
        DialogPane dialogPane = (DialogPane) this.unsavedFileView.getNode();
        ButtonType buttonType = dialogPane.getButtonTypes().stream()
                .filter(type -> type.getButtonData() == answer)
                .findFirst()
                .orElseThrow();
        robot.interact(() -> ((Button) dialogPane.lookupButton(buttonType)).fire());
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
