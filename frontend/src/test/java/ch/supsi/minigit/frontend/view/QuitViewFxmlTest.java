package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.controller.QuitController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.scene.control.Button;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// quit from the menu, the command line and the close button of the window: without a repository there is nothing to save
// (Q&A 7: the GUI starts without one), a new repository is not saved (user story 1)
class QuitViewFxmlTest extends BaseFxTest {

    private MiniGitModel model;

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        // @Start runs before the @BeforeEach of BaseFxTest: without this the application would get the model
        // of the previous test, which could be quitting already
        setSingleton(MiniGitModel.class, null);
        setSingleton(QuitController.class, null);
        this.model = MiniGitModel.getInstance();
        new MainFx().start(stage);
    }

    // the repository of the backend is shared by all the tests: each one starts without a repository, like the GUI
    @BeforeEach
    @AfterEach
    void closeTheRepository() {
        RepositoryModel.getInstance().setCurrentRepository(null);
    }

    // a failed test must not leave the dialog waiting for an answer
    @AfterEach
    void closeTheDialog(FxRobot robot) {
        robot.interact(() -> QuitViewFxml.getInstance().close());
    }

    @Test
    void theQuitMenuClosesTheWindowWithoutUnsavedChanges(FxRobot robot) {
        robot.interact(() -> menuItem(robot, "quitMenuItem").fire());

        assertFalse(this.primaryStage.isShowing());
        assertTrue(this.model.isQuitting());
    }

    @Test
    void theQuitCommandClosesTheWindowWithoutUnsavedChanges(FxRobot robot) {
        robot.interact(() -> {
            robot.lookup("#commandTextField").queryAs(TextField.class).setText("quit");
            robot.lookup("#enterButton").queryButton().fire();
        });

        assertFalse(this.primaryStage.isShowing());
    }

    @Test
    void theCloseButtonClosesTheWindowWithoutUnsavedChanges(FxRobot robot) {
        robot.interact(this::requestClose);

        assertFalse(this.primaryStage.isShowing());
    }

    @Test
    void withUnsavedChangesNoKeepsTheWindowOpen(FxRobot robot) {
        this.closeWithANewRepository(robot);

        this.answer(robot, "dialog.no");

        assertTrue(this.primaryStage.isShowing());
        assertFalse(this.model.isQuitting());
    }

    @Test
    void withUnsavedChangesYesQuitsWithoutSaving(FxRobot robot) {
        this.closeWithANewRepository(robot);

        this.answer(robot, "dialog.yes");

        assertFalse(this.primaryStage.isShowing());
        assertTrue(this.model.isQuitting());
    }

    private void closeWithANewRepository(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        assertTrue(this.model.hasUnsavedChanges());

        robot.interact(this::requestClose);

        // the dialog is over the window, which is still open
        assertTrue(isShowing(QuitViewFxml.getInstance()));
        assertTrue(this.primaryStage.isShowing());
    }

    // the dialog is a window of its own: its buttons are found from its pane
    private void answer(FxRobot robot, String buttonKey) {
        Button button = robot.from(QuitViewFxml.getInstance().getNode()).lookup(this.model.translate(buttonKey)).queryButton();
        robot.interact(button::fire);

        assertFalse(isShowing(QuitViewFxml.getInstance()));
    }

    // like the close button of the window
    private void requestClose() {
        this.primaryStage.fireEvent(new WindowEvent(this.primaryStage, WindowEvent.WINDOW_CLOSE_REQUEST));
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
