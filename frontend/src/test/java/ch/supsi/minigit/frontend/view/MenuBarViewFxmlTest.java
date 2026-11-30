package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.GUI.AboutViewFxml;
import ch.supsi.minigit.frontend.view.GUI.HelpViewFxml;
import javafx.scene.control.Label;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuBarViewFxmlTest extends BaseFxTest {

    // the model used by the application of this test (the singleton is reset before every test)
    private MiniGitModel model;

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        // @Start runs before the @BeforeEach of BaseFxTest: the application must get a new model and a new controller,
        // and the repository of the backend, shared by all the tests, must be closed as when the GUI starts (Q&A 7)
        RepositoryModel.getInstance().setCurrentRepository(null);
        setSingleton(MiniGitModel.class, null);
        setSingleton(RepositoryController.class, null);
        this.model = MiniGitModel.getInstance();
        new MainFx().start(stage);
    }

    @AfterEach
    void closeDialogs(FxRobot robot) {
        robot.interact(() -> {
            HelpViewFxml.getInstance().close();
            AboutViewFxml.getInstance().close();
        });
        RepositoryModel.getInstance().setCurrentRepository(null);
    }

    // Q&A 7: the GUI starts without a repository, only new, open, quit, preferences, about and help are enabled
    @Test
    void withoutARepositoryOnlyTheApplicationActionsAreEnabled(FxRobot robot) {
        for (String item : List.of("newMenuItem", "openMenuItem", "quitMenuItem", "preferencesMenuItem",
                "aboutMenuItem", "helpMenuItem")) {
            assertFalse(menuItem(robot, item).isDisable(), item);
        }
        for (String item : List.of("saveMenuItem", "saveAsMenuItem", "newBranchMenuItem", "newFileMenuItem",
                "editFileMenuItem", "saveFileMenuItem", "resetFileMenuItem", "deleteFileMenuItem")) {
            assertTrue(menuItem(robot, item).isDisable(), item);
        }
    }

    @Test
    void aNewRepositoryEnablesSaveAsNewBranchAndNewFile(FxRobot robot) {
        robot.interact(() -> menuItem(robot, "newMenuItem").fire());

        // the new repository has no name yet: save as gives it one
        assertTrue(menuItem(robot, "saveMenuItem").isDisable());
        assertFalse(menuItem(robot, "saveAsMenuItem").isDisable());
        // it is already in its main branch
        assertFalse(menuItem(robot, "newBranchMenuItem").isDisable());
        assertFalse(menuItem(robot, "newFileMenuItem").isDisable());
        // no file is selected
        for (String item : List.of("editFileMenuItem", "saveFileMenuItem", "resetFileMenuItem", "deleteFileMenuItem")) {
            assertTrue(menuItem(robot, item).isDisable(), item);
        }
    }

    @Test
    void theHelpMenuOpensTheHelpDialogWithEveryCommand(FxRobot robot) {
        robot.interact(() -> menuItem(robot, "helpMenuItem").fire());

        assertTrue(isShowing(HelpViewFxml.getInstance()));
        TextArea helpTextArea = robot.from(HelpViewFxml.getInstance().getNode()).lookup("#helpTextArea").queryAs(TextArea.class);
        assertEquals(String.join("\n", this.model.getHelp()), helpTextArea.getText());
    }

    @Test
    void theAboutMenuOpensTheAboutDialogWithTheApplicationInfo(FxRobot robot) {
        robot.interact(() -> menuItem(robot, "aboutMenuItem").fire());

        assertTrue(isShowing(AboutViewFxml.getInstance()));
        assertEquals("MiniGit", aboutLabel(robot, "#applicationNameLabel"));
        assertEquals("Matteo Maruca\nAndrea Pezzolla\nGiovanni Davide Russo", aboutLabel(robot, "#developersLabel"));
        assertEquals(this.model.translate("about.versionWithBuildDate", this.model.getClientVersion(), this.model.getClientBuildDate()),
                aboutLabel(robot, "#clientVersionLabel"));
        assertEquals(this.model.translate("about.versionWithBuildDate", this.model.getBackendVersion(), this.model.getBackendBuildDate()),
                aboutLabel(robot, "#backendVersionLabel"));
    }

    // the versions and the build dates are the ones of the build: Maven filled the resources of both jars
    @Test
    void theVersionsOfTheAboutAreTheOnesOfTheBuild() {
        for (String version : List.of(this.model.getClientVersion(), this.model.getBackendVersion())) {
            assertFalse(version.contains("${"), version);
        }

        // the build dates would not be parsed if Maven had not filled them
        assertDoesNotThrow(this.model::getClientBuildDate);
        assertDoesNotThrow(this.model::getBackendBuildDate);
    }

    private static String aboutLabel(FxRobot robot, String id) {
        return robot.from(AboutViewFxml.getInstance().getNode()).lookup(id).queryAs(Label.class).getText();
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
