package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.FileController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.GUI.NewFileViewFxml;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// "New file..." asks the name of the file immediately (user story 9): the new empty file appears selected in the file manager,
// a duplicate name gives an error message in the feedback area
class NewFileViewFxmlTest extends BaseFxTest {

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

    // a failed test must not leave the dialog open
    @AfterEach
    void closeTheDialogAndTheRepository(FxRobot robot) {
        robot.interact(() -> NewFileViewFxml.getInstance().close());
        RepositoryModel.getInstance().setCurrentRepository(null);
    }

    @Test
    void thereIsNoNewFileWithoutARepository(FxRobot robot) {
        assertTrue(robot.lookup("#newFileButton").queryButton().isDisabled());
        assertTrue(menuItem(robot, "newFileMenuItem").isDisable());
    }

    @Test
    void aNewRepositoryEnablesTheNewFile(FxRobot robot) {
        newRepository(robot);

        assertFalse(robot.lookup("#newFileButton").queryButton().isDisabled());
        assertFalse(menuItem(robot, "newFileMenuItem").isDisable());
    }

    @Test
    void theNewFileButtonAsksTheNameImmediately(FxRobot robot) {
        newRepository(robot);

        robot.interact(() -> robot.lookup("#newFileButton").queryButton().fire());

        assertTrue(isShowing(NewFileViewFxml.getInstance()));
        assertEquals("", fileNameTextField(robot).getText());
        // an empty name cannot be given
        assertTrue(createButton(robot).isDisabled());
    }

    @Test
    void theNewFileMenuAsksTheNameImmediately(FxRobot robot) {
        newRepository(robot);

        robot.interact(() -> menuItem(robot, "newFileMenuItem").fire());

        assertTrue(isShowing(NewFileViewFxml.getInstance()));
    }

    @Test
    void theNewEmptyFileAppearsSelectedInTheFileManager(FxRobot robot) {
        newRepository(robot);

        createFile(robot, "a.txt");

        assertFalse(isShowing(NewFileViewFxml.getInstance()));
        assertEquals(List.of("a.txt"), fileManager(robot).getItems());
        assertEquals("a.txt", fileManager(robot).getSelectionModel().getSelectedItem());
        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
        assertTrue(this.model.hasUnsavedChanges());
        assertTrue(feedback(robot).contains(this.model.translate("file.new.created", "a.txt")));
    }

    @Test
    void aDuplicateNameGivesAnErrorMessage(FxRobot robot) {
        newRepository(robot);
        createFile(robot, "a.txt");

        createFile(robot, "a.txt");

        assertFalse(isShowing(NewFileViewFxml.getInstance()));
        assertTrue(feedback(robot).endsWith(this.model.translate("file.error.alreadyExists", "a.txt")));
        assertEquals(List.of("a.txt"), fileManager(robot).getItems());
    }

    @Test
    void aBlankNameGivesAnErrorMessage(FxRobot robot) {
        newRepository(robot);

        createFile(robot, "   ");

        assertTrue(feedback(robot).endsWith(this.model.translate("name.error.invalid", "   ")));
        assertEquals(List.of(), fileManager(robot).getItems());
    }

    @Test
    void theDialogStartsWithoutTheNameOfThePreviousFile(FxRobot robot) {
        newRepository(robot);
        createFile(robot, "a.txt");

        robot.interact(() -> robot.lookup("#newFileButton").queryButton().fire());

        assertEquals("", fileNameTextField(robot).getText());
    }

    @Test
    void cancelClosesTheDialogWithoutCreatingTheFile(FxRobot robot) {
        newRepository(robot);
        robot.interact(() -> robot.lookup("#newFileButton").queryButton().fire());

        robot.interact(() -> {
            fileNameTextField(robot).setText("a.txt");
            dialogNode(robot, "#cancelButton", Button.class).fire();
        });

        assertFalse(isShowing(NewFileViewFxml.getInstance()));
        assertEquals(List.of(), fileManager(robot).getItems());
    }

    private static void newRepository(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
    }

    // like the user: New file..., then the name and Create
    private static void createFile(FxRobot robot, String fileName) {
        robot.interact(() -> robot.lookup("#newFileButton").queryButton().fire());

        robot.interact(() -> {
            fileNameTextField(robot).setText(fileName);
            createButton(robot).fire();
        });
    }

    // the dialog is a window of its own: its nodes are found from its pane
    private static <T extends Node> T dialogNode(FxRobot robot, String query, Class<T> type) {
        return robot.from(NewFileViewFxml.getInstance().getNode()).lookup(query).queryAs(type);
    }

    private static TextField fileNameTextField(FxRobot robot) {
        return dialogNode(robot, "#fileNameTextField", TextField.class);
    }

    private static Button createButton(FxRobot robot) {
        return dialogNode(robot, "#createButton", Button.class);
    }

    @SuppressWarnings("unchecked")
    private static ListView<String> fileManager(FxRobot robot) {
        return robot.lookup("#fileManagerView").queryAs(ListView.class);
    }

    private static String feedback(FxRobot robot) {
        return robot.lookup("#userFeedbackBar").queryAs(TextArea.class).getText();
    }

    // the menu items are not nodes: they are found through the menus of the menu bar
    private static MenuItem menuItem(FxRobot robot, String id) {
        return robot.lookup("#menuBar").queryAs(MenuBar.class).getMenus().stream()
                .flatMap(menu -> menu.getItems().stream())
                .filter(item -> id.equals(item.getId()))
                .findFirst()
                .orElseThrow();
    }
}
