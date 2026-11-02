package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.controller.MiniGitControllerFacade;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.FileController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
        MiniGitControllerFacade.getInstance().addFiles("b.txt", "a.txt");

        executeCommand(robot, "clear");

        assertEquals(List.of("a.txt", "b.txt"), fileManager(robot).getItems());
    }

    @Test
    void theSelectedFileIsKeptInTheModel(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        MiniGitControllerFacade.getInstance().addFiles("a.txt", "b.txt");
        executeCommand(robot, "clear");

        robot.interact(() -> fileManager(robot).getSelectionModel().select("b.txt"));

        assertEquals(Optional.of("b.txt"), this.model.getSelectedFile());
    }

    @Test
    void aDeletedFileIsNotShownNorSelectedAnymore(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        MiniGitControllerFacade.getInstance().addFiles("a.txt", "b.txt");
        executeCommand(robot, "clear");
        robot.interact(() -> fileManager(robot).getSelectionModel().select("a.txt"));

        MiniGitControllerFacade.getInstance().removeFiles("a.txt");
        executeCommand(robot, "clear");

        assertEquals(List.of("b.txt"), fileManager(robot).getItems());
        assertEquals(Optional.empty(), this.model.getSelectedFile());
        assertEquals(null, fileManager(robot).getSelectionModel().getSelectedItem());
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
