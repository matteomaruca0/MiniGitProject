package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.event.ActionEvent;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToolBarViewFxmlTest extends BaseFxTest {

    private MiniGitModel model;

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        MainFx application = this.newApplication();
        this.model = instance(MiniGitModel.class);
        application.start(stage);
    }

    @Test
    void withoutARepositoryOnlyNewIsEnabled(FxRobot robot) {
        assertFalse(isDisabled(robot, "#newButton"));
        for (String button : List.of("#saveButton", "#saveAsButton", "#newBranchButton", "#newFileButton",
                "#editFileButton", "#saveFileButton", "#resetButton", "#deleteFileButton")) {
            assertTrue(isDisabled(robot, button), button);
        }
    }

    @Test
    void aNewRepositoryEnablesSaveAsNewBranchAndNewFile(FxRobot robot) {
        newRepository(robot);

        assertTrue(isDisabled(robot, "#saveButton"));
        assertFalse(isDisabled(robot, "#saveAsButton"));
        assertFalse(isDisabled(robot, "#newBranchButton"));
        assertFalse(isDisabled(robot, "#newFileButton"));
        for (String button : List.of("#editFileButton", "#saveFileButton", "#resetButton", "#deleteFileButton")) {
            assertTrue(isDisabled(robot, button), button);
        }
    }

    @Test
    void saveAsIsStillEnabledForARepositoryWithAName(FxRobot robot) {
        newRepository(robot);
        instance(RepositoryModel.class).getCurrentRepository().setName("minigit");
        executeCommand(robot, "clear");

        assertFalse(isDisabled(robot, "#saveButton"));
        assertFalse(isDisabled(robot, "#saveAsButton"));
    }

    @Test
    void aSelectedFileEnablesEditAndDelete(FxRobot robot) {
        newRepository(robot);
        robot.interact(() -> this.model.createFile("a.txt"));
        executeCommand(robot, "clear");

        assertFalse(isDisabled(robot, "#editFileButton"));
        assertFalse(isDisabled(robot, "#deleteFileButton"));
        assertTrue(isDisabled(robot, "#saveFileButton"));
        assertTrue(isDisabled(robot, "#resetButton"));
    }

    @Test
    void theFileInEditModeEnablesSaveAndReset(FxRobot robot) {
        newRepository(robot);
        robot.interact(() -> this.model.createFile("a.txt"));
        executeCommand(robot, "clear");

        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());

        assertTrue(isDisabled(robot, "#editFileButton"));
        assertFalse(isDisabled(robot, "#saveFileButton"));
        assertFalse(isDisabled(robot, "#resetButton"));
    }

    private static void newRepository(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
    }

    private static void executeCommand(FxRobot robot, String commandLine) {
        TextField commandTextField = robot.lookup("#commandTextField").queryAs(TextField.class);

        robot.interact(() -> {
            commandTextField.setText(commandLine);
            commandTextField.fireEvent(new ActionEvent());
        });
    }

    private static boolean isDisabled(FxRobot robot, String id) {
        return robot.lookup(id).queryButton().isDisabled();
    }
}
