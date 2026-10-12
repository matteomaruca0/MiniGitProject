package ch.supsi.minigit.frontend;

import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainFxTest extends BaseFxTest {

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        new MainFx().start(stage);
    }

    @Test
    void windowOpensWithMiniGitTitle(FxRobot robot) {
        robot.interact(() -> {
            // Controllo che la finestra sia visibile e che il titolo sia lo stesso di MainFx.java
            assertTrue(primaryStage.isShowing());
            assertEquals(MainFx.APP_TITLE, primaryStage.getTitle());
        });
    }
}
