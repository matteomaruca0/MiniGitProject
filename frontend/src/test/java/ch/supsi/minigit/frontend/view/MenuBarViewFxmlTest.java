package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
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

    private MiniGitModel model;

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        MainFx application = this.newApplication();
        this.model = instance(MiniGitModel.class);
        application.start(stage);
    }

    @AfterEach
    void closeDialogs(FxRobot robot) {
        robot.interact(() -> {
            instance(HelpViewFxml.class).close();
            instance(AboutViewFxml.class).close();
        });
    }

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

        assertTrue(menuItem(robot, "saveMenuItem").isDisable());
        assertFalse(menuItem(robot, "saveAsMenuItem").isDisable());
        assertFalse(menuItem(robot, "newBranchMenuItem").isDisable());
        assertFalse(menuItem(robot, "newFileMenuItem").isDisable());
        for (String item : List.of("editFileMenuItem", "saveFileMenuItem", "resetFileMenuItem", "deleteFileMenuItem")) {
            assertTrue(menuItem(robot, item).isDisable(), item);
        }
    }

    @Test
    void theHelpMenuOpensTheHelpDialogWithEveryCommand(FxRobot robot) {
        robot.interact(() -> menuItem(robot, "helpMenuItem").fire());

        assertTrue(isShowing(instance(HelpViewFxml.class)));
        TextArea helpTextArea = robot.from(instance(HelpViewFxml.class).getNode()).lookup("#helpTextArea").queryAs(TextArea.class);
        assertEquals(String.join("\n", this.model.getHelp()), helpTextArea.getText());
    }

    @Test
    void theAboutMenuOpensTheAboutDialogWithTheApplicationInfo(FxRobot robot) {
        robot.interact(() -> menuItem(robot, "aboutMenuItem").fire());

        assertTrue(isShowing(instance(AboutViewFxml.class)));
        assertEquals("MiniGit", aboutLabel(robot, "#applicationNameLabel"));
        assertEquals("Matteo Maruca\nAndrea Pezzolla\nGiovanni Davide Russo", aboutLabel(robot, "#developersLabel"));
        assertEquals(this.model.translate("about.versionWithBuildDate", this.model.getClientVersion(), this.model.getClientBuildDate()),
                aboutLabel(robot, "#clientVersionLabel"));
        assertEquals(this.model.translate("about.versionWithBuildDate", this.model.getBackendVersion(), this.model.getBackendBuildDate()),
                aboutLabel(robot, "#backendVersionLabel"));
    }

    @Test
    void theVersionsOfTheAboutAreTheOnesOfTheBuild() {
        for (String version : List.of(this.model.getClientVersion(), this.model.getBackendVersion())) {
            assertFalse(version.contains("${"), version);
        }

        assertDoesNotThrow(this.model::getClientBuildDate);
        assertDoesNotThrow(this.model::getBackendBuildDate);
    }

    private String aboutLabel(FxRobot robot, String id) {
        return robot.from(instance(AboutViewFxml.class).getNode()).lookup(id).queryAs(Label.class).getText();
    }

    private static MenuItem menuItem(FxRobot robot, String id) {
        return robot.lookup("#menuBar").queryAs(MenuBar.class).getMenus().stream()
                .flatMap(menu -> menu.getItems().stream())
                .filter(item -> id.equals(item.getId()))
                .findFirst()
                .orElseThrow();
    }
}
