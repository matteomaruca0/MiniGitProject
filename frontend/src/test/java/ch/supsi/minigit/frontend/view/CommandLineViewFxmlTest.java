package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.GUI.AboutViewFxml;
import ch.supsi.minigit.frontend.view.GUI.HelpViewFxml;
import ch.supsi.minigit.frontend.view.GUI.PreferencesViewFxml;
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

    // the model used by the application of this test (a new one for every test)
    private MiniGitModel model;

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        // a new application for every test, with no repository open as when the GUI starts (Q&A 7)
        MainFx application = this.newApplication();
        this.model = instance(MiniGitModel.class);
        application.start(stage);
    }

    @AfterEach
    void closeDialogs(FxRobot robot) {
        robot.interact(() -> {
            instance(PreferencesViewFxml.class).close();
            instance(HelpViewFxml.class).close();
            instance(AboutViewFxml.class).close();
        });
    }

    // Q&A 7: the GUI starts without a repository, the commands are enabled once one is created or opened

    @Test
    void withoutARepositoryTheCommandsOnTheRepositorySayNoRepositoryIsOpen(FxRobot robot) {
        // the command line is always enabled: help and clear do not need a repository
        TextField commandTextField = robot.lookup("#commandTextField").queryAs(TextField.class);
        assertFalse(commandTextField.isDisabled());

        robot.interact(() -> {
            commandTextField.setText("touch a.txt");
            commandTextField.fireEvent(new ActionEvent());
        });

        assertEquals(this.model.translate("repository.error.notOpen"), feedbackText(robot));
    }

    @Test
    void theCommandLineIsEnabledByANewRepository(FxRobot robot) {
        newRepository(robot);

        assertFalse(robot.lookup("#commandTextField").queryAs(TextField.class).isDisabled());
        assertFalse(robot.lookup("#enterButton").queryButton().isDisabled());
    }

    @Test
    void theEnterButtonSendsTheCommandToTheModel(FxRobot robot) {
        newRepository(robot);
        TextField commandTextField = robot.lookup("#commandTextField").queryAs(TextField.class);

        robot.interact(() -> {
            commandTextField.setText("branch -l");
            robot.lookup("#enterButton").queryButton().fire();
        });

        assertEquals("branch -l", this.model.getCurrentCommand());
    }

    @Test
    void pressingEnterInTheCommandLineSendsTheCommandToTheModel(FxRobot robot) {
        newRepository(robot);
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

    // DIALOGS: preferences, about and quit are only in the menu bar, the command line does not offer them

    @Test
    void theMenuIsNotACommandOfTheCommandLine(FxRobot robot) {
        for (String command : List.of("about", "preferences", "quit", "h", "p", "a", "q")) {
            enter(robot, command);

            assertEquals(this.model.translate("command.error.notFound", command), feedbackText(robot), command);
        }
        assertFalse(isShowing(instance(HelpViewFxml.class)));
    }

    @Test
    void helpListsTheCommandsInTheFeedbackArea(FxRobot robot) {
        enter(robot, "help");

        // the help of the backend ends with help itself
        assertEquals(this.model.getHelp().getLast(), feedbackText(robot));
        assertFalse(isShowing(instance(HelpViewFxml.class)));
    }

    @Test
    void aWrongSyntaxShowsTheUsageInTheFeedbackArea(FxRobot robot) {
        enter(robot, "touch");

        assertEquals(this.model.translate("command.error.usage", "touch FILE..."), feedbackText(robot));
    }

    private static void newRepository(FxRobot robot) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
    }

    // types the command line and presses enter, in a new repository
    private void enter(FxRobot robot, String commandLine) {
        newRepository(robot);
        TextField commandTextField = robot.lookup("#commandTextField").queryAs(TextField.class);

        robot.interact(() -> {
            commandTextField.setText(commandLine);
            commandTextField.fireEvent(new ActionEvent());
        });
    }

    // the feedback area shows the feedback of the new repository too: the one of the command is the last
    private String feedbackText(FxRobot robot) {
        List<String> messages = robot.lookup("#userFeedbackBar").queryAs(TextArea.class).getText().lines().toList();
        return messages.get(messages.size() - 1);
    }

    private String helpText(FxRobot robot) {
        return robot.from(instance(HelpViewFxml.class).getNode()).lookup("#helpTextArea").queryAs(TextArea.class).getText();
    }
}
