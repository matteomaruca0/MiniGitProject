package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.controller.MiniGitControllerFacade;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.FileController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

// the text editor shows the last saved content of the file selected in the file manager (user story 18)
class TextEditorViewFxmlTest extends BaseFxTest {

    private MiniGitModel model;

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
        new MainFx().start(stage);
    }

    @AfterEach
    void closeTheRepository() {
        RepositoryModel.getInstance().setCurrentRepository(null);
    }

    @Test
    void nothingIsShownWithoutASelectedFile(FxRobot robot) {
        assertEquals("", currentFileName(robot).getText());
        assertEquals("", textEditor(robot).getText());
    }

    @Test
    void theEditorIsNotEditableUntilEditFile(FxRobot robot) {
        assertFalse(textEditor(robot).isEditable());
    }

    @Test
    void selectingAFileShowsItsNameAndItsLastSavedContent(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        this.model.createFile("a.txt");
        this.model.createFile("b.txt");
        MiniGitControllerFacade.getInstance().saveFileContent(new SaveFileRequest("a.txt", "hello\nworld"));
        executeCommand(robot, "clear");

        robot.interact(() -> fileManager(robot).getSelectionModel().select("a.txt"));

        assertEquals("a.txt", currentFileName(robot).getText());
        assertEquals("hello\nworld", textEditor(robot).getText());

        robot.interact(() -> fileManager(robot).getSelectionModel().select("b.txt"));

        assertEquals("b.txt", currentFileName(robot).getText());
        assertEquals("", textEditor(robot).getText());
    }

    @Test
    void aDeletedFileIsNotShownAnymore(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        this.model.createFile("a.txt");
        MiniGitControllerFacade.getInstance().saveFileContent(new SaveFileRequest("a.txt", "hello"));
        executeCommand(robot, "clear");
        assertEquals("hello", textEditor(robot).getText());

        // like rm a.txt: the model cannot delete files yet
        MiniGitControllerFacade.getInstance().removeFiles("a.txt");
        executeCommand(robot, "clear");

        assertEquals("", currentFileName(robot).getText());
        assertEquals("", textEditor(robot).getText());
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
