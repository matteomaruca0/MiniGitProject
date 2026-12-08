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
        // a new application for every test, with no repository open as when the GUI starts (Q&A 7)
        MainFx application = this.newApplication();
        application.start(stage);
    }

    @Test
    void windowOpensWithMiniGitTitle(FxRobot robot) {
        robot.interact(() -> {
            // Controllo che la finestra sia visibile e che il titolo sia lo stesso di MainFx.java
            assertTrue(primaryStage.isShowing());
            assertEquals(MainFx.APP_TITLE, primaryStage.getTitle());
        });
    }

    @Test
    void guiTextsAreInTheLanguageOfThePreferences(FxRobot robot) {
        // Le view caricano gli FXML con il bundle della lingua scelta nelle preferenze
        ResourceBundle translations = instance(MiniGitModel.class).getResourceBundle();

        robot.interact(() -> {
            assertEquals(translations.getString("commandLine.label"), robot.lookup("#commandLabel").queryAs(Label.class).getText());
            assertEquals(translations.getString("action.newRepository"), robot.lookup("#newButton").queryButton().getText());
        });
    }
}
