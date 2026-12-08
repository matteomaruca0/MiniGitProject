package ch.supsi.minigit.frontend.view.CLI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteVCSCommandCommand;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.event.QuitEvent;
import ch.supsi.minigit.frontend.model.*;
import com.google.inject.Inject;

import java.util.*;

// the terminal of the CLI: it reads the command lines of the user and shows their output.
// It starts with the welcome and the menu of the CLI (new, open, save, save as, preferences, help, about, quit),
// the CLI has neither a menu bar nor a tool bar; once a repository is open, it shows the commands on the repository
public class TerminalViewCli implements ControlledCliView {

    // the prompt without an open repository, e.g. minigit>; also the name of a new repository never saved, e.g. minigit(main)>
    private static final String NO_REPOSITORY_PROMPT = "minigit";

    private static final String PROMPT_END = "> ";

    private static final String CLEAR_SCREEN = "\033[H\033[2J";

    private boolean running = true;

    private final CliConsoleInterface console;

    private ApplicationEventHandler applicationModel;

    private CommandEventHandler commandModel;

    private RepositoryEventHandler repositoryModel;

    private TranslationsEventHandler translationsModel;

    private FeedbackEventHandler feedbackModel;

    private ExecuteVCSCommandCommand executeVCSCommandCommand;
    // the Command of every action asked by a command line: clear has none, a terminal is not cleared
    private final Map<CliMenuCommand, Command> menuCliCommands = new EnumMap<>(CliMenuCommand.class);

    // the single console of the CLI (see CliDiModule): the tests use their own console
    @Inject
    protected TerminalViewCli(CliConsoleInterface console) {
        this.console = console;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.commandModel = model;
        this.applicationModel = model;
        this.repositoryModel = model;
        this.translationsModel = model;
        this.feedbackModel = model;
        this.executeVCSCommandCommand = (ExecuteVCSCommandCommand) commands.get("executeVCSCommandCommand");
        for (CliMenuCommand cliMenuCommand : CliMenuCommand.values())
            this.menuCliCommands.put(cliMenuCommand, commands.get(cliMenuCommand.getCommandName()));
    }

    @Override
    public void run() {
        // in the language of the preferences, applied at startup
        this.console.println(this.translationsModel.translate("cli.welcome"));
        this.printMenu();
        this.console.println(this.translationsModel.translate("cli.helpHint"));
        this.console.println();
        this.printPrompt();

        Optional<String> commandLine = this.console.readLine();
        while (this.running && commandLine.isPresent()) {
            boolean repositoryWasOpen = this.repositoryModel.isOpenRepo();

            //Main loop
            String line = commandLine.get();
            Optional<CliMenuCommand> cliMenuCommand = CliMenuCommand.of(line);
            if (cliMenuCommand.isPresent()){
                this.menuCliCommands.get(cliMenuCommand.get()).execute();
            } else {
                this.executeVCSCommandCommand.setUserCommand(line);
                this.executeVCSCommandCommand.execute();
            }

            if (this.feedbackModel.getFeedbackMessages().isEmpty()){
                this.console.print(CLEAR_SCREEN);
            }

            if (!this.running) {
                return;
            }

            this.console.println();
            this.printPrompt();
            commandLine = this.console.readLine();
        }
        this.console.println();
    }

    public void onQuitEvent(QuitEvent event) {
        // the application quits: the loop ends after the current command
        this.running = false;
    }

    // e.g. minigit> without an open repository, myrepo(main)> for the repository myrepo on the branch main
    private void printPrompt() {
        String prompt = this.repositoryModel.getCurrentRepositoryName()
                .or(() -> this.repositoryModel.isOpenRepo() ? Optional.of(NO_REPOSITORY_PROMPT) : Optional.empty())
                .map(repository -> repository + this.repositoryModel.getCurrentBranchName()
                        .map(branch -> "(" + branch + ")")
                        .orElse(""))
                .orElse(NO_REPOSITORY_PROMPT);

        this.console.print(prompt + PROMPT_END);
    }

    private void printMenu() {
        int width = Arrays.stream(CliMenuCommand.values()).mapToInt(c -> c.getKey().length()).max().orElse(0);
        for (CliMenuCommand command : CliMenuCommand.values()) {
            this.console.println(String.format("%-" + width + "s", command.getKey()) + " -> "
                    + this.translationsModel.translate(command.getDescriptionKey()));
        }
    }
}
