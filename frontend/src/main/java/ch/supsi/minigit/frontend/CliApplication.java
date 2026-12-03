package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ConfirmQuitCommand;
import ch.supsi.minigit.frontend.command.ExecuteCliCommandCommand;
import ch.supsi.minigit.frontend.command.SavePreferencesCommand;
import ch.supsi.minigit.frontend.command.QuitCommand;
import ch.supsi.minigit.frontend.command.ShowAboutCommand;
import ch.supsi.minigit.frontend.command.ShowHelpCommand;
import ch.supsi.minigit.frontend.command.ShowPreferencesCommand;
import ch.supsi.minigit.frontend.controller.AboutController;
import ch.supsi.minigit.frontend.controller.AboutEventController;
import ch.supsi.minigit.frontend.controller.CommandEventController;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.HelpController;
import ch.supsi.minigit.frontend.controller.HelpEventController;
import ch.supsi.minigit.frontend.controller.PreferencesController;
import ch.supsi.minigit.frontend.controller.PreferencesEventController;
import ch.supsi.minigit.frontend.controller.QuitController;
import ch.supsi.minigit.frontend.controller.QuitEventController;
import ch.supsi.minigit.frontend.event.FeedbackAddEvent;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.CLI.AboutViewCli;
import ch.supsi.minigit.frontend.view.CLI.ControlledCliView;
import ch.supsi.minigit.frontend.view.DialogView;
import ch.supsi.minigit.frontend.view.CLI.HelpViewCli;
import ch.supsi.minigit.frontend.view.CLI.PreferencesViewCli;
import ch.supsi.minigit.frontend.view.CLI.QuitViewCli;
import ch.supsi.minigit.frontend.view.CLI.TerminalViewCli;
import ch.supsi.minigit.frontend.view.GUI.UserFeedbackViewFxml;
import ch.supsi.minigit.frontend.view.UncontrolledView;
import ch.supsi.minigit.frontend.view.CLI.UserFeedbackViewCli;

import java.util.HashMap;
import java.util.List;

// the CLI client: the same models and controllers of the GUI, with the views of the terminal
public class CliApplication {

    private static CliApplication myself;

    // the concrete classes appear only where the instances are created (getInstance): then they are used through their interfaces
    final private MiniGitEventHandler miniGitModel;
    final private ControlledCliView terminalView;
    final private DialogView preferencesView;
    final private DialogView helpView;
    final private DialogView aboutView;
    final private DialogView quitView;
    final private UserFeedbackViewCli userFeedbackView;
    final private CommandEventController commandExecutionController;
    final private PreferencesEventController preferencesController;
    final private HelpEventController helpController;
    final private AboutEventController aboutController;
    final private QuitEventController quitController;

    protected CliApplication() {
        // MODELS
        this.miniGitModel = MiniGitModel.getInstance();

        // VIEWS
        this.terminalView = TerminalViewCli.getInstance();
        this.preferencesView = PreferencesViewCli.getInstance();
        this.helpView = HelpViewCli.getInstance();
        this.aboutView = AboutViewCli.getInstance();
        this.quitView = QuitViewCli.getInstance();
        this.userFeedbackView = UserFeedbackViewCli.getInstance();

        // CONTROLLERS
        this.commandExecutionController = CommandExecutionController.getInstance();
        this.preferencesController = PreferencesController.getInstance();
        this.helpController = HelpController.getInstance();
        this.aboutController = AboutController.getInstance();
        this.quitController = QuitController.getInstance();

        // COMMANDS
        HashMap<String, Command> commands = new HashMap<>();

        Command executeCliCommandCommand = new ExecuteCliCommandCommand(this.commandExecutionController);
        commands.put("executeCliCommandCommand", executeCliCommandCommand);

        Command showPreferencesCommand = new ShowPreferencesCommand(this.preferencesController);
        commands.put("showPreferencesCommand", showPreferencesCommand);

        Command savePreferencesCommand = new SavePreferencesCommand(this.preferencesController);
        commands.put("savePreferencesCommand", savePreferencesCommand);

        Command showHelpCommand = new ShowHelpCommand(this.helpController);
        commands.put("showHelpCommand", showHelpCommand);

        Command showAboutCommand = new ShowAboutCommand(this.aboutController);
        commands.put("showAboutCommand", showAboutCommand);

        Command quitCommand = new QuitCommand(this.quitController);
        commands.put("quitCommand", quitCommand);

        Command confirmQuitCommand = new ConfirmQuitCommand(this.quitController);
        commands.put("confirmQuitCommand", confirmQuitCommand);

        // SCAFFOLDING of M-V-C
        this.terminalView.initialize(commands, this.miniGitModel);
        this.preferencesView.initialize(commands, this.miniGitModel);
        this.helpView.initialize(commands, this.miniGitModel);
        this.aboutView.initialize(commands, this.miniGitModel);
        this.quitView.initialize(commands, this.miniGitModel);
        this.userFeedbackView.initialize(this.miniGitModel);
        this.preferencesController.initialize(this.preferencesView);
        this.helpController.initialize(this.helpView);
        this.aboutController.initialize(this.aboutView);
        this.quitController.initialize(this.quitView);

        // OBSERVERS: every feedback (command output, preferences) is printed by the feedback view
        this.miniGitModel.addObserver(this.userFeedbackView::onNewFeedbackMessage, FeedbackAddEvent.class);
    }

    public static CliApplication getInstance() {
        if (myself == null) {
            myself = new CliApplication();
        }

        return myself;
    }

    public void start() {
        this.terminalView.run();
    }

}
