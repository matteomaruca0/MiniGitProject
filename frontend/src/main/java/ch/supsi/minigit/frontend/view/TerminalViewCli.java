package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteCliCommandCommand;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.ApplicationEventHandler;
import ch.supsi.minigit.frontend.model.CommandAction;
import ch.supsi.minigit.frontend.model.CommandEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// the terminal of the CLI: it reads the command lines of the user and shows their output.
// It starts with the welcome and the menu of the CLI (new, open, save, save as, preferences, help, about, quit),
// the CLI has neither a menu bar nor a tool bar; once a repository is open, it shows the commands on the repository
public class TerminalViewCli implements ControlledCliView {

    // the prompt without an open repository, e.g. minigit>; also the name of a new repository never saved, e.g. minigit(main)>
    private static final String NO_REPOSITORY_PROMPT = "minigit";

    private static final String PROMPT_END = "> ";

    private static TerminalViewCli myself;

    private final CliConsoleInterface console;

    private ApplicationEventHandler applicationModel;

    private CommandEventHandler commandModel;

    private RepositoryEventHandler repositoryModel;

    private TranslationsEventHandler translationsModel;

    private ExecuteCliCommandCommand executeCliCommandCommand;

    // the Command of every action asked by a command line: clear has none, a terminal is not cleared
    private final Map<CommandAction, Command> actionCommands = new EnumMap<>(CommandAction.class);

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
        this.actionCommands.put(CommandAction.OPEN_PREFERENCES, commands.get("showPreferencesCommand"));
        this.actionCommands.put(CommandAction.OPEN_HELP, commands.get("showHelpCommand"));
        this.actionCommands.put(CommandAction.OPEN_ABOUT, commands.get("showAboutCommand"));
        this.actionCommands.put(CommandAction.QUIT, commands.get("quitCommand"));
        // the repository lifecycle, like the file menu of the GUI
        this.actionCommands.put(CommandAction.NEW_REPOSITORY, commands.get("newRepositoryCommand"));
        this.actionCommands.put(CommandAction.OPEN_REPOSITORY, commands.get("showOpenRepositoryCommand"));
        this.actionCommands.put(CommandAction.SAVE_REPOSITORY, commands.get("saveRepositoryCommand"));
        this.actionCommands.put(CommandAction.SAVE_REPOSITORY_AS, commands.get("showSaveRepoAsCommand"));
        this.applicationModel = model;
        this.commandModel = model;
        this.repositoryModel = model;
        this.translationsModel = model;
    }

    @Override
    public void run() {
        // in the language of the preferences, applied at startup
        this.console.println(this.translationsModel.translate("cli.welcome"));
        this.commandModel.getCliMenu().forEach(this.console::println);
        this.console.println(this.translationsModel.translate("cli.helpHint"));
        this.printPrompt();

        Optional<String> commandLine = this.console.readLine();
        while (commandLine.isPresent()) {
            boolean repositoryWasOpen = this.repositoryModel.isOpenRepo();

            this.executeCliCommandCommand.setUserCommand(commandLine.get());
            this.executeCliCommandCommand.execute();

            // preferences, help, about, open and save as: their views show them on this terminal, like the dialogs of the GUI
            this.commandModel.getRequestedAction()
                    .map(this.actionCommands::get)
                    .ifPresent(Command::execute);

            // a new or an opened repository: the user can now work on it with the commands on the repository
            if (!repositoryWasOpen && this.repositoryModel.isOpenRepo()) {
                this.printRepositoryCommands();
            }

            // quit asks the user first if there are unsaved changes: the user can also go back to the terminal
            if (this.applicationModel.isQuitting()) {
                return;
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
        // a terminal cannot be redrawn: the output of the current command follows the one of the previous commands;
        // clear does nothing in the CLI, only the GUI clears its output area
        this.commandModel.getCurrentCommandOutput().forEach(this.console::println);
    }

    private void printRepositoryCommands() {
        this.console.println(this.translationsModel.translate("cli.repositoryCommands"));
        this.commandModel.getRepositoryHelp().forEach(this.console::println);
    }

    // e.g. minigit> without an open repository, myrepo(main)> for the repository myrepo on the branch main,
    // minigit(main)> for a new repository, which has a name only once it is saved
    private void printPrompt() {
        String prompt = this.repositoryModel.getCurrentRepositoryName()
                .or(() -> this.repositoryModel.isOpenRepo() ? Optional.of(NO_REPOSITORY_PROMPT) : Optional.empty())
                .map(repository -> repository + this.repositoryModel.getCurrentBranchName()
                        .map(branch -> "(" + branch + ")")
                        .orElse(""))
                .orElse(NO_REPOSITORY_PROMPT);

        this.console.print(prompt + PROMPT_END);
    }

}
