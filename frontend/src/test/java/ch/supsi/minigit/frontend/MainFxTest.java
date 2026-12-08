package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainFxTest extends BaseFxTest {

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        MainFx application = this.newApplication();
        application.start(stage);
    }

    @Test
    void windowOpensWithMiniGitTitle(FxRobot robot) {
        robot.interact(() -> {
            assertTrue(primaryStage.isShowing());
            assertEquals(MainFx.APP_TITLE, primaryStage.getTitle());
        });
    }

    @Test
    void guiTextsAreInTheLanguageOfThePreferences(FxRobot robot) {
        ResourceBundle translations = instance(MiniGitModel.class).getResourceBundle();

        robot.interact(() -> {
            assertEquals(translations.getString("commandLine.label"), robot.lookup("#commandLabel").queryAs(Label.class).getText());
            assertEquals(translations.getString("action.newRepository"), robot.lookup("#newButton").queryButton().getText());
        });
    }
}
