package ch.supsi.minigit.frontend.view;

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
        // a new application for every test, with no repository open as when the GUI starts (Q&A 7)
        MainFx application = this.newApplication();
        this.model = instance(MiniGitModel.class);
        application.start(stage);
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
        this.createFiles(robot, "b.txt", "a.txt");

        executeCommand(robot, "clear");

        assertEquals(List.of("a.txt", "b.txt"), fileManager(robot).getItems());
    }

    @Test
    void theSelectedFileIsKeptInTheModel(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        this.createFiles(robot, "a.txt", "b.txt");
        executeCommand(robot, "clear");

        // the last new file is selected: the user selects another one
        robot.interact(() -> fileManager(robot).getSelectionModel().select("a.txt"));

        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
    }

    @Test
    void aDeletedFileIsNotShownNorSelectedAnymore(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        this.createFiles(robot, "a.txt", "b.txt");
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
        assertEquals(this.model.translate("userFeedback.placeholder")+ "\n" +
                        this.model.translate("repository.new.created")+ "\n" +
                        this.model.translate("file.new.created", "b.txt") + "\n" +
                        this.model.translate("file.new.created", "a.txt") + "\n",
                feedbackText(robot));
    }

    @Test
    void touchingAFileThatExistsShowsItInTheFeedbackArea(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        executeCommand(robot, "touch a.txt");

        executeCommand(robot, "touch a.txt b.txt");

        assertEquals(List.of("a.txt", "b.txt"), fileManager(robot).getItems());
        assertTrue(feedbackText(robot).endsWith(this.model.translate("file.error.alreadyExists", "a.txt") + "\n"
                + this.model.translate("file.new.created", "b.txt") + "\n"));
    }

    @Test
    void lsListsTheFilesInTheFeedbackArea(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        executeCommand(robot, "touch b.txt a.txt");
        //executeCommand(robot, "clear"); TODO we dont have this VCS commands

        executeCommand(robot, "ls");

        assertEquals(this.model.translate("userFeedback.placeholder")+ "\n" +
                this.model.translate("repository.new.created")+ "\n" +
                this.model.translate("file.new.created", "b.txt") + "\n" +
                this.model.translate("file.new.created", "a.txt") + "\n" +
                "a.txt\nb.txt\n", feedbackText(robot));
    }

    @Test
    void rmRemovesTheFilesFromTheFileManager(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        executeCommand(robot, "touch a.txt b.txt c.txt");

        executeCommand(robot, "rm a.txt missing.txt");

        assertEquals(List.of("b.txt", "c.txt"), fileManager(robot).getItems());
        assertEquals(this.model.translate("userFeedback.placeholder")+ "\n"
                        + this.model.translate("repository.new.created")+ "\n"
                        + this.model.translate("file.new.created", "a.txt") + "\n"
                        + this.model.translate("file.new.created", "b.txt") + "\n"
                        + this.model.translate("file.new.created", "c.txt") + "\n"
                        + this.model.translate("file.deleted", "a.txt") + "\n"
                        + this.model.translate("file.error.notFound", "missing.txt") + "\n",
                feedbackText(robot));
    }

    // through the model, as the new file dialog does: on the JavaFX thread, the model notifies the views
    private void createFiles(FxRobot robot, String... fileNames) {
        for (String fileName : fileNames) {
            robot.interact(() -> this.model.createFile(fileName));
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
