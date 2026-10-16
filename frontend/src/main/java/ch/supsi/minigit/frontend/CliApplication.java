package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteCliCommandCommand;
import ch.supsi.minigit.frontend.command.SavePreferencesCommand;
import ch.supsi.minigit.frontend.command.ShowPreferencesCommand;
import ch.supsi.minigit.frontend.controller.CommandEventController;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.PreferencesController;
import ch.supsi.minigit.frontend.controller.PreferencesEventController;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.ControlledCliView;
import ch.supsi.minigit.frontend.view.DialogView;
import ch.supsi.minigit.frontend.view.PreferencesViewCli;
import ch.supsi.minigit.frontend.view.TerminalViewCli;
import ch.supsi.minigit.frontend.view.UncontrolledView;
import ch.supsi.minigit.frontend.view.UserFeedbackViewCli;

import java.util.HashMap;
import java.util.List;

// the CLI client: the same models and controllers of the GUI, with the views of the terminal
public class CliApplication {

    private static CliApplication myself;

    // the concrete classes appear only where the instances are created (getInstance): then they are used through their interfaces
    final private MiniGitEventHandler miniGitModel;
    final private ControlledCliView terminalView;
    final private DialogView preferencesView;
    final private UncontrolledView userFeedbackView;
    final private CommandEventController commandExecutionController;
    final private PreferencesEventController preferencesController;

    protected CliApplication() {
        // MODELS
        this.miniGitModel = MiniGitModel.getInstance();

        // VIEWS
        this.terminalView = TerminalViewCli.getInstance();
        this.preferencesView = PreferencesViewCli.getInstance();
        this.userFeedbackView = UserFeedbackViewCli.getInstance();

        // CONTROLLERS
        this.commandExecutionController = CommandExecutionController.getInstance();
        this.preferencesController = PreferencesController.getInstance();

        // COMMANDS
        HashMap<String, Command> commands = new HashMap<>();

        Command executeCliCommandCommand = new ExecuteCliCommandCommand(this.commandExecutionController);
        commands.put("executeCliCommandCommand", executeCliCommandCommand);

        Command showPreferencesCommand = new ShowPreferencesCommand(this.preferencesController);
        commands.put("showPreferencesCommand", showPreferencesCommand);

        Command savePreferencesCommand = new SavePreferencesCommand(this.preferencesController);
        commands.put("savePreferencesCommand", savePreferencesCommand);

        // SCAFFOLDING of M-V-C
        this.terminalView.initialize(commands, this.miniGitModel);
        this.preferencesView.initialize(commands, this.miniGitModel);
        this.userFeedbackView.initialize(this.miniGitModel);

        this.commandExecutionController.initialize(List.of(
                this.terminalView
        ));

        this.preferencesController.initialize(this.preferencesView, List.of(
                this.userFeedbackView
        ));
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
