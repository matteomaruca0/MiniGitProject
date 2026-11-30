package ch.supsi.minigit.frontend.view.CLI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteCliCommandCommand;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.ApplicationEventHandler;
import ch.supsi.minigit.frontend.model.CommandEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;

import java.util.HashMap;
import java.util.Optional;

// the terminal of the CLI: it reads the command lines of the user and shows their output
public class TerminalViewCli implements ControlledCliView {

    // the prompt without an open repository, e.g. minigit>
    private static final String NO_REPOSITORY_PROMPT = "minigit";

    private static final String PROMPT_END = "> ";

    // ANSI escape codes: moves the cursor to the top left corner and clears the screen
    private static final String CLEAR_SCREEN = "\033[H\033[2J";

    private static TerminalViewCli myself;

    private final CliConsoleInterface console;

    private ApplicationEventHandler applicationModel;

    private CommandEventHandler commandModel;

    private RepositoryEventHandler repositoryModel;

    private TranslationsEventHandler translationsModel;

    private ExecuteCliCommandCommand executeCliCommandCommand;

    private Command showPreferencesCommand;

    private Command showHelpCommand;

    private Command showAboutCommand;

    private Command quitCommand;

    // allows tests to use their own console
    protected TerminalViewCli(CliConsoleInterface console) {
        this.console = console;
    }

    public static TerminalViewCli getInstance() {
        if (myself == null) {
            myself = new TerminalViewCli(CliConsole.getInstance());
        }

        return myself;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.executeCliCommandCommand = (ExecuteCliCommandCommand) commands.get("executeCliCommandCommand");
        this.showPreferencesCommand = commands.get("showPreferencesCommand");
        this.showHelpCommand = commands.get("showHelpCommand");
        this.showAboutCommand = commands.get("showAboutCommand");
        this.quitCommand = commands.get("quitCommand");
        this.applicationModel = model;
        this.commandModel = model;
        this.repositoryModel = model;
        this.translationsModel = model;
    }

    //TODO need to change because at the moment take only VCS command not normal command Menu (open, save, about, help...)
    @Override
    public void run() {
        // in the language of the preferences, applied at startup
        this.console.println(this.translationsModel.translate("cli.welcome"));
        this.printPrompt();

        Optional<String> commandLine = this.console.readLine();
        while (commandLine.isPresent()) {
            this.executeCliCommandCommand.setUserCommand(commandLine.get());
            this.executeCliCommandCommand.execute();

            // preferences, help and about: their views show them on this terminal, like the dialogs of the GUI
            if (this.commandModel.hasRequestedPreferences()) {
                this.showPreferencesCommand.execute();
            }
            if (this.commandModel.hasRequestedHelp()) {
                this.showHelpCommand.execute();
            }
            if (this.commandModel.hasRequestedAbout()) {
                this.showAboutCommand.execute();
            }
            // quit asks the user first if there are unsaved changes: the user can also go back to the terminal
            if (this.commandModel.hasRequestedQuit()) {
                this.quitCommand.execute();
                if (this.applicationModel.isQuitting()) {
                    return;
                }
            }

            // the prompt is printed after the output of the command, which can change the current branch (checkout)
            this.printPrompt();
            commandLine = this.console.readLine();
        }

        // the end of the input (Ctrl+D, or the end of a piped input): nothing else can be read, not even the answer
        // to quit without saving. Ctrl+D does not end the line of the prompt: the shell of the user starts on a new line
        this.console.println();
    }

    @Override
    public void update() {
        // a terminal cannot be redrawn: the output of the current command follows the one of the previous commands
        if (this.commandModel.hasClearedOutput()) {
            this.console.print(CLEAR_SCREEN);
        }
        this.commandModel.getCurrentCommandOutput().forEach(this.console::println);
    }

    // e.g. minigit> without an open repository, myrepo(main)> for the repository myrepo on the branch main
    private void printPrompt() {
        String prompt = this.repositoryModel.getCurrentRepositoryName()
                .map(repository -> repository + this.repositoryModel.getCurrentBranchName()
                        .map(branch -> "(" + branch + ")")
                        .orElse(""))
                .orElse(NO_REPOSITORY_PROMPT);

        this.console.print(prompt + PROMPT_END);
    }

}
