package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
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

    // the model used by the application of this test (the singleton is reset before every test)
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
        RepositoryModel.getInstance().setCurrentRepository(null);
    }

    // Q&A 7: the GUI starts without a repository, the commands are enabled once one is created or opened

    @Test
    void theCommandLineIsDisabledWithoutARepository(FxRobot robot) {
        assertTrue(robot.lookup("#commandTextField").queryAs(TextField.class).isDisabled());
        assertTrue(robot.lookup("#enterButton").queryButton().isDisabled());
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

    // DIALOGS: preferences, help and about open the same dialogs as the menu, without feedback
    //TODO this type of commands are not VCS commands so they have to be in the frontend
    //We dont test them like a VCS commands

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
        return robot.from(HelpViewFxml.getInstance().getNode()).lookup("#helpTextArea").queryAs(TextArea.class).getText();
    }
}
