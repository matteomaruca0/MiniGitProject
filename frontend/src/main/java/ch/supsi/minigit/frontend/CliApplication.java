package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteCliCommandCommand;
import ch.supsi.minigit.frontend.controller.CommandEventController;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.model.AbstractModel;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.ControlledCliView;
import ch.supsi.minigit.frontend.view.TerminalViewCli;

import java.util.HashMap;
import java.util.List;

// the CLI client: the same models and controllers of the GUI, with the views of the terminal
public class CliApplication {

    private static CliApplication myself;

    final private AbstractModel miniGitModel;
    final private ControlledCliView terminalView;
    final private CommandEventController commandExecutionController;

    protected CliApplication() {
        // MODELS
        this.miniGitModel = MiniGitModel.getInstance();

        // VIEWS
        this.terminalView = TerminalViewCli.getInstance();

        // CONTROLLERS
        this.commandExecutionController = CommandExecutionController.getInstance();

        // COMMANDS
        HashMap<String, Command> commands = new HashMap<>();

        Command executeCliCommandCommand = new ExecuteCliCommandCommand(this.commandExecutionController);
        commands.put("executeCliCommandCommand", executeCliCommandCommand);

        // SCAFFOLDING of M-V-C
        this.terminalView.initialize(commands, this.miniGitModel);

        this.commandExecutionController.initialize(List.of(
                this.terminalView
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
