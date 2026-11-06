package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.event.ActionEvent;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandLineViewFxmlTest extends BaseFxTest {

    // the model used by the application of this test (the singleton is reset before every test)
    private MiniGitModel model;

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        this.model = MiniGitModel.getInstance();
        new MainFx().start(stage);
    }

    @AfterEach
    void closeDialogs(FxRobot robot) {
        robot.interact(() -> {
            PreferencesViewFxml.getInstance().close();
            HelpViewFxml.getInstance().close();
            AboutViewFxml.getInstance().close();
        });
    }

    @Test
    void theEnterButtonSendsTheCommandToTheModel(FxRobot robot) {
        TextField commandTextField = robot.lookup("#commandTextField").queryAs(TextField.class);

        robot.interact(() -> {
            commandTextField.setText("branch -l");
            robot.lookup("#enterButton").queryButton().fire();
        });

        assertEquals("branch -l", this.model.getCurrentCommand());
    }

    @Test
    void pressingEnterInTheCommandLineSendsTheCommandToTheModel(FxRobot robot) {
        TextField commandTextField = robot.lookup("#commandTextField").queryAs(TextField.class);

        robot.interact(() -> {
            commandTextField.setText("checkout main");
            commandTextField.fireEvent(new ActionEvent());
        });

        assertEquals("checkout main", this.model.getCurrentCommand());
    }

    // the expected messages are translated in the language of the preferences, the command names are not

    @Test
    void anUnknownCommandIsShownInTheFeedbackArea(FxRobot robot) {
        enter(robot, "push origin main");

        assertEquals(this.model.translate("command.error.notFound", "push"), feedbackText(robot));
    }

    // the requirements leave ls to the CLI, but the GUI command line offers it too
    @Test
    void lsIsACommandOfTheGuiToo(FxRobot robot) {
        enter(robot, "ls -a");

        assertEquals(this.model.translate("command.error.usage", "ls [-l] [FILE...]"), feedbackText(robot));
    }

    // DIALOGS: preferences, help and about open the same dialogs as the menu, without feedback

    @Test
    void preferencesOpensThePreferencesDialog(FxRobot robot) {
        enter(robot, "preferences");

        assertTrue(isShowing(PreferencesViewFxml.getInstance()));
        assertEquals(this.model.translate("userFeedback.placeholder"), feedbackText(robot));
    }

    @Test
    void helpOpensTheHelpDialogWithEveryCommand(FxRobot robot) {
        enter(robot, "help");

        assertTrue(isShowing(HelpViewFxml.getInstance()));
        assertEquals(this.model.translate("userFeedback.placeholder"), feedbackText(robot));

        // the synopses at the start of the lines, without the padding before the descriptions
        List<String> synopses = helpText(robot).lines()
                .map(line -> line.substring(0, line.indexOf(" -> ")).stripTrailing())
                .toList();
        assertEquals(List.of("touch FILE...", "rm FILE...", "ls [-l] [FILE...]", "cat FILE...", "commit -m \"message\" FILE...",
                "branch -l", "branch -s", "branch -d BRANCH", "checkout BRANCH", "checkout -b BRANCH", "merge BRANCH",
                "clear", "help", "about", "preferences", "quit"), synopses);
    }

    @Test
    void aboutOpensTheAboutDialog(FxRobot robot) {
        enter(robot, "about");

        assertTrue(isShowing(AboutViewFxml.getInstance()));
        assertEquals(this.model.translate("userFeedback.placeholder"), feedbackText(robot));
    }

    @Test
    void aWrongSyntaxOfADialogCommandShowsTheUsageWithoutTheDialog(FxRobot robot) {
        enter(robot, "help touch");

        assertFalse(isShowing(HelpViewFxml.getInstance()));
        assertEquals(this.model.translate("command.error.usage", "help"), feedbackText(robot));
    }

    @Test
    void aWrongSyntaxShowsTheUsageInTheFeedbackArea(FxRobot robot) {
        enter(robot, "touch");

        assertEquals(this.model.translate("command.error.usage", "touch FILE..."), feedbackText(robot));
    }

    @Test
    void clearEmptiesTheFeedbackArea(FxRobot robot) {
        enter(robot, "push");
        enter(robot, "clear");

        assertEquals(this.model.translate("userFeedback.placeholder"), feedbackText(robot));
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

    private String helpText(FxRobot robot) {
        return robot.from(HelpViewFxml.getInstance().getNode()).lookup("#helpTextArea").queryAs(TextArea.class).getText();
    }
}
