package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ConfirmQuitCommand;
import ch.supsi.minigit.frontend.command.ExecuteCliCommandCommand;
import ch.supsi.minigit.frontend.command.NewRepositoryCommand;
import ch.supsi.minigit.frontend.command.OpenRepositoryCommand;
import ch.supsi.minigit.frontend.command.QuitCommand;
import ch.supsi.minigit.frontend.command.SavePreferencesCommand;
import ch.supsi.minigit.frontend.command.SaveRepositoryAsCommand;
import ch.supsi.minigit.frontend.command.SaveRepositoryCommand;
import ch.supsi.minigit.frontend.command.ShowAboutCommand;
import ch.supsi.minigit.frontend.command.ShowHelpCommand;
import ch.supsi.minigit.frontend.command.ShowOpenRepositoryCommand;
import ch.supsi.minigit.frontend.command.ShowPreferencesCommand;
import ch.supsi.minigit.frontend.command.ShowSaveRepoAsCommand;
import ch.supsi.minigit.frontend.controller.AboutEventController;
import ch.supsi.minigit.frontend.controller.CommandEventController;
import ch.supsi.minigit.frontend.controller.HelpEventController;
import ch.supsi.minigit.frontend.controller.PreferencesEventController;
import ch.supsi.minigit.frontend.controller.QuitEventController;
import ch.supsi.minigit.frontend.controller.RepositoryEventController;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.view.ControlledCliView;
import ch.supsi.minigit.frontend.view.DialogView;
import ch.supsi.minigit.frontend.view.UncontrolledView;
import com.google.inject.Inject;
import com.google.inject.name.Named;

import java.util.HashMap;
import java.util.List;

// the CLI client: the same models and controllers of the GUI, with the views of the terminal
public class CliApplication {

    // the concrete classes appear only in the modules of the dependency injection (CliDiModule):
    // here the model, the views and the controllers are injected through their interfaces
    private final MiniGitEventHandler miniGitModel;

    // VIEWS
    private final ControlledCliView terminalView;
    private final DialogView preferencesView;
    private final DialogView helpView;
    private final DialogView aboutView;
    private final DialogView quitView;
    private final DialogView openRepositoryView;
    private final DialogView saveRepositoryAsView;
    private final UncontrolledView userFeedbackView;

    // CONTROLLERS
    private final CommandEventController commandExecutionController;
    private final PreferencesEventController preferencesController;
    private final HelpEventController helpController;
    private final AboutEventController aboutController;
    private final QuitEventController quitController;
    private final RepositoryEventController repositoryController;

    @Inject
    protected CliApplication(MiniGitEventHandler miniGitModel,
                             @Named("terminal") ControlledCliView terminalView,
                             @Named("preferences") DialogView preferencesView,
                             @Named("help") DialogView helpView,
                             @Named("about") DialogView aboutView,
                             @Named("quit") DialogView quitView,
                             @Named("openRepository") DialogView openRepositoryView,
                             @Named("saveRepositoryAs") DialogView saveRepositoryAsView,
                             @Named("userFeedback") UncontrolledView userFeedbackView,
                             CommandEventController commandExecutionController,
                             PreferencesEventController preferencesController,
                             HelpEventController helpController,
                             AboutEventController aboutController,
                             QuitEventController quitController,
                             RepositoryEventController repositoryController) {
        // MODELS
        this.miniGitModel = miniGitModel;

        // VIEWS
        this.terminalView = terminalView;
        this.preferencesView = preferencesView;
        this.helpView = helpView;
        this.aboutView = aboutView;
        this.quitView = quitView;
        // the same questions with both persistences: the saved repositories are numbered, none with the file system
        this.openRepositoryView = openRepositoryView;
        this.saveRepositoryAsView = saveRepositoryAsView;
        this.userFeedbackView = userFeedbackView;

        // CONTROLLERS
        this.commandExecutionController = commandExecutionController;
        this.preferencesController = preferencesController;
        this.helpController = helpController;
        this.aboutController = aboutController;
        this.quitController = quitController;
        this.repositoryController = repositoryController;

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

        // the repository lifecycle, like the file menu of the GUI: the CLI does not edit the files,
        // so there are no pending edits to save or discard before leaving the repository
        Command newRepositoryCommand = new NewRepositoryCommand(this.repositoryController);
        commands.put("newRepositoryCommand", newRepositoryCommand);

        Command showOpenRepositoryCommand = new ShowOpenRepositoryCommand(this.repositoryController);
        commands.put("showOpenRepositoryCommand", showOpenRepositoryCommand);

        Command openRepositoryCommand = new OpenRepositoryCommand(this.repositoryController);
        commands.put("openRepositoryCommand", openRepositoryCommand);

        // a repository never saved is saved as: the controller asks its name first
        Command saveRepositoryCommand = new SaveRepositoryCommand(this.repositoryController);
        commands.put("saveRepositoryCommand", saveRepositoryCommand);

        Command showSaveRepoAsCommand = new ShowSaveRepoAsCommand(this.repositoryController);
        commands.put("showSaveRepoAsCommand", showSaveRepoAsCommand);

        Command saveRepositoryAsCommand = new SaveRepositoryAsCommand(this.repositoryController);
        commands.put("saveRepositoryAsCommand", saveRepositoryAsCommand);

        // SCAFFOLDING of M-V-C
        this.terminalView.initialize(commands, this.miniGitModel);
        this.preferencesView.initialize(commands, this.miniGitModel);
        this.helpView.initialize(commands, this.miniGitModel);
        this.aboutView.initialize(commands, this.miniGitModel);
        this.quitView.initialize(commands, this.miniGitModel);
        this.openRepositoryView.initialize(commands, this.miniGitModel);
        this.saveRepositoryAsView.initialize(commands, this.miniGitModel);
        this.userFeedbackView.initialize(this.miniGitModel);

        this.commandExecutionController.initialize(List.of(
                this.terminalView
        ));

        this.preferencesController.initialize(this.preferencesView, List.of(
                this.userFeedbackView
        ));

        this.helpController.initialize(this.helpView);
        this.aboutController.initialize(this.aboutView);

        // the terminal stops reading the command lines by itself, once the application quits
        this.quitController.initialize(this.quitView, List.of());

        // the feedback of new, open, save and save as; the prompt shows the open repository by itself
        this.repositoryController.initialize(this.saveRepositoryAsView, this.openRepositoryView, List.of(
                this.userFeedbackView
        ));
    }

    public void start() {
        this.terminalView.run();
    }

}
