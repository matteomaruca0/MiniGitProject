package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.dto.FileContentDTO;
import ch.supsi.minigit.backend.application.interfaces.MiniGitControllerFacadeInterface;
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

class TextEditorViewFxmlTest extends BaseFxTest {

    private MiniGitModel model;

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        MainFx application = this.newApplication();
        this.model = instance(MiniGitModel.class);
        application.start(stage);
    }

    @Test
    void nothingIsShownWithoutASelectedFile(FxRobot robot) {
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
        instance(MiniGitControllerFacadeInterface.class).saveFile(new FileContentDTO("a.txt", "hello\nworld"));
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
        instance(MiniGitControllerFacadeInterface.class).saveFile(new FileContentDTO("a.txt", "hello"));
        executeCommand(robot, "clear");
        assertEquals("hello", textEditor(robot).getText());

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
