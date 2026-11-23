package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.FileController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.event.ActionEvent;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// the buttons of the tool bar are enabled only when their action makes sense (Q&A 7, user stories 10 and 12)
class ToolBarViewFxmlTest extends BaseFxTest {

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

        // the new repository has no name yet: save as gives it one
        assertTrue(isDisabled(robot, "#saveButton"));
        assertFalse(isDisabled(robot, "#saveAsButton"));
        // it is already in its main branch
        assertFalse(isDisabled(robot, "#newBranchButton"));
        assertFalse(isDisabled(robot, "#newFileButton"));
        // no file is selected
        for (String button : List.of("#editFileButton", "#saveFileButton", "#resetButton", "#deleteFileButton")) {
            assertTrue(isDisabled(robot, button), button);
        }
    }

    @Test
    void saveAsIsStillEnabledForARepositoryWithAName(FxRobot robot) {
        newRepository(robot);
        RepositoryModel.getInstance().getCurrentRepository().setName("minigit");
        executeCommand(robot, "clear");

        assertFalse(isDisabled(robot, "#saveButton"));
        assertFalse(isDisabled(robot, "#saveAsButton"));
    }

    @Test
    void aSelectedFileEnablesEditAndDelete(FxRobot robot) {
        newRepository(robot);
        this.model.createFile("a.txt");
        executeCommand(robot, "clear");

        assertFalse(isDisabled(robot, "#editFileButton"));
        assertFalse(isDisabled(robot, "#deleteFileButton"));
        // save and reset only in edit mode
        assertTrue(isDisabled(robot, "#saveFileButton"));
        assertTrue(isDisabled(robot, "#resetButton"));
    }

    @Test
    void theFileInEditModeEnablesSaveAndReset(FxRobot robot) {
        newRepository(robot);
        this.model.createFile("a.txt");
        executeCommand(robot, "clear");

        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());

        assertTrue(isDisabled(robot, "#editFileButton"));
        assertFalse(isDisabled(robot, "#saveFileButton"));
        assertFalse(isDisabled(robot, "#resetButton"));
    }

    private static void newRepository(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
    }

    // a command refreshes the views with the changes made directly on the model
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
