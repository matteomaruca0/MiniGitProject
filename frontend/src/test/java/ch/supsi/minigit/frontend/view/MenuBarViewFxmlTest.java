package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import javafx.event.ActionEvent;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MenuBarViewFxmlTest extends BaseFxTest {

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        new MainFx().start(stage);
    }

    @Test
    void theHelpMenuShowsTheSameAsTheHelpCommand(FxRobot robot) {
        robot.interact(() -> menuItem(robot, "helpMenuItem").fire());
        String helpMenu = feedbackText(robot);

        enter(robot, "clear");
        enter(robot, "help");

        assertEquals(feedbackText(robot), helpMenu);
    }

    // the menu items are not nodes: they are found through the menus of the menu bar
    private static MenuItem menuItem(FxRobot robot, String id) {
        return robot.lookup("#menuBar").queryAs(MenuBar.class).getMenus().stream()
                .flatMap(menu -> menu.getItems().stream())
                .filter(item -> id.equals(item.getId()))
                .findFirst()
                .orElseThrow();
    }

    // types the command line and presses enter
    private void enter(FxRobot robot, String commandLine) {
        TextField commandTextField = robot.lookup("#commandTextField").queryAs(TextField.class);

        robot.interact(() -> {
            commandTextField.setText(commandLine);
            commandTextField.fireEvent(new ActionEvent());
        });
    }

    private String feedbackText(FxRobot robot) {
        return robot.lookup("#userFeedbackBar").queryAs(TextArea.class).getText();
    }
}
