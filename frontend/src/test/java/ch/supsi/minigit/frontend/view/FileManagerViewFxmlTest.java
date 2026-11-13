package ch.supsi.minigit.frontend.view;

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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// the file manager shows the files of the current branch of the backend, refreshed after every change
class FileManagerViewFxmlTest extends BaseFxTest {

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
    void thereAreNoFilesWithoutARepository(FxRobot robot) {
        assertEquals(List.of(), fileManager(robot).getItems());
    }

    @Test
    void aNewRepositoryHasNoFiles(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());

        assertEquals(List.of(), fileManager(robot).getItems());
        assertEquals("main", robot.lookup("#currentBranchName").queryAs(Label.class).getText());
    }

    @Test
    void theFilesOfTheBackendAreShownAfterACommand(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        this.createFiles("b.txt", "a.txt");

        executeCommand(robot, "clear");

        assertEquals(List.of("a.txt", "b.txt"), fileManager(robot).getItems());
    }

    @Test
    void theSelectedFileIsKeptInTheModel(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        this.createFiles("a.txt", "b.txt");
        executeCommand(robot, "clear");

        // the last new file is selected: the user selects another one
        robot.interact(() -> fileManager(robot).getSelectionModel().select("a.txt"));

        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
    }

    @Test
    void aDeletedFileIsNotShownNorSelectedAnymore(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        this.createFiles("a.txt", "b.txt");
        executeCommand(robot, "clear");
        robot.interact(() -> fileManager(robot).getSelectionModel().select("a.txt"));

        executeCommand(robot, "rm a.txt");

        assertEquals(List.of("b.txt"), fileManager(robot).getItems());
        assertEquals(Optional.empty(), this.model.getSelectedFile());
        assertEquals(null, fileManager(robot).getSelectionModel().getSelectedItem());
    }

    // FILESYSTEM COMMANDS of the command line

    @Test
    void touchShowsTheNewFilesWithTheirFeedback(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        //executeCommand(robot, "clear");

        executeCommand(robot, "touch b.txt a.txt");

        assertEquals(List.of("a.txt", "b.txt"), fileManager(robot).getItems());
        assertEquals(this.model.translate("repository.new.created")+ "\n" +
                        this.model.translate("file.new.created", "b.txt") + "\n" +
                        this.model.translate("file.new.created", "a.txt"),
                feedbackText(robot));
    }

    @Test
    void touchingAFileThatExistsShowsItInTheFeedbackArea(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        executeCommand(robot, "touch a.txt");

        executeCommand(robot, "touch a.txt b.txt");

        assertEquals(List.of("a.txt", "b.txt"), fileManager(robot).getItems());
        assertTrue(feedbackText(robot).endsWith(this.model.translate("file.error.alreadyExists", "a.txt") + "\n"
                + this.model.translate("file.new.created", "b.txt")));
    }

    @Test
    void lsListsTheFilesInTheFeedbackArea(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        executeCommand(robot, "touch b.txt a.txt");
        //executeCommand(robot, "clear"); TODO we dont have this VCS commands

        executeCommand(robot, "ls");

        assertEquals(this.model.translate("repository.new.created")+ "\n" +
                this.model.translate("file.new.created", "b.txt") + "\n" +
                this.model.translate("file.new.created", "a.txt") + "\n" +
                "a.txt\nb.txt", feedbackText(robot));
    }

    @Test
    void rmRemovesTheFilesFromTheFileManager(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        executeCommand(robot, "touch a.txt b.txt c.txt");

        //executeCommand(robot, "clear"); TODO we dont have this VCS commands

        executeCommand(robot, "rm a.txt missing.txt");

        assertEquals(List.of("b.txt", "c.txt"), fileManager(robot).getItems());
        assertEquals(this.model.translate("repository.new.created")+ "\n"
                        + this.model.translate("file.new.created", "a.txt") + "\n"
                        + this.model.translate("file.new.created", "b.txt") + "\n"
                        + this.model.translate("file.new.created", "c.txt") + "\n"
                        + this.model.translate("file.deleted", "a.txt") + "\n"
                        + this.model.translate("file.error.notFound", "missing.txt"),
                feedbackText(robot));
    }

    // through the model, as the new file dialog does
    private void createFiles(String... fileNames) {
        for (String fileName : fileNames) {
            this.model.createFile(fileName);
        }
    }

    @SuppressWarnings("unchecked")
    private static ListView<String> fileManager(FxRobot robot) {
        return robot.lookup("#fileManagerView").queryAs(ListView.class);
    }

    private static String feedbackText(FxRobot robot) {
        return robot.lookup("#userFeedbackBar").queryAs(TextArea.class).getText();
    }

    private static void executeCommand(FxRobot robot, String command) {
        robot.interact(() -> {
            robot.lookup("#commandTextField").queryAs(TextField.class).setText(command);
            robot.lookup("#enterButton").queryButton().fire();
        });
    }
}
