package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.interfaces.MiniGitControllerFacadeInterface;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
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
        // a new application for every test, with no repository open as when the GUI starts (Q&A 7)
        MainFx application = this.newApplication();
        this.model = instance(MiniGitModel.class);
        application.start(stage);
    }

    @Test
    void nothingIsShownWithoutASelectedFile(FxRobot robot) {
        // the label shows its placeholder until a file is selected
        assertEquals(this.model.translate("current.default.file"), currentFileName(robot).getText());
        assertEquals("", textEditor(robot).getText());
    }

    @Test
    void theEditorIsNotEditableUntilEditFile(FxRobot robot) {
        assertFalse(textEditor(robot).isEditable());
    }

    @Test
    void selectingAFileShowsItsNameAndItsLastSavedContent(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        robot.interact(() -> this.model.createFile("a.txt"));
        robot.interact(() -> this.model.createFile("b.txt"));
        instance(MiniGitControllerFacadeInterface.class).saveFileContent(new SaveFileRequest("a.txt", "hello\nworld"));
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
        robot.interact(() -> this.model.createFile("a.txt"));
        instance(MiniGitControllerFacadeInterface.class).saveFileContent(new SaveFileRequest("a.txt", "hello"));
        executeCommand(robot, "clear");
        assertEquals("hello", textEditor(robot).getText());

        // like rm a.txt: the model cannot delete files yet
        instance(MiniGitControllerFacadeInterface.class).removeFiles("a.txt");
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
