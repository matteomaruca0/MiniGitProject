package ch.supsi.minigit.frontend.view.CLI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteVCSCommandCommand;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.event.QuitEvent;
import ch.supsi.minigit.frontend.model.*;
import com.google.inject.Inject;

import java.util.*;

public class TerminalViewCli implements ControlledCliView {

    private static final String NO_REPOSITORY_PROMPT = "minigit";

    private static final String PROMPT_END = "> ";

    private boolean running = true;

    private final CliConsoleInterface console;

    private ApplicationEventHandler applicationModel;

    private CommandEventHandler commandModel;

    private RepositoryEventHandler repositoryModel;

    private TranslationsEventHandler translationsModel;

    private ExecuteVCSCommandCommand executeVCSCommandCommand;
    private final Map<CliMenuCommand, Command> menuCliCommands = new EnumMap<>(CliMenuCommand.class);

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
        this.executeVCSCommandCommand = (ExecuteVCSCommandCommand) commands.get("executeVCSCommandCommand");
        for (CliMenuCommand cliMenuCommand : CliMenuCommand.values())
            this.menuCliCommands.put(cliMenuCommand, commands.get(cliMenuCommand.getCommandName()));
    }

    @Override
    public void run() {
        this.console.println(this.translationsModel.translate("cli.welcome"));
        this.printMenu();
        this.console.println(this.translationsModel.translate("cli.helpHint"));
        this.console.println();
        this.printPrompt();

        Optional<String> commandLine = this.console.readLine();
        while (this.running && commandLine.isPresent()) {
            boolean repositoryWasOpen = this.repositoryModel.isOpenRepo();

            String line = commandLine.get();
            Optional<CliMenuCommand> cliMenuCommand = CliMenuCommand.of(line);
            if (cliMenuCommand.isPresent()){
                this.menuCliCommands.get(cliMenuCommand.get()).execute();
            } else {
                this.executeVCSCommandCommand.setUserCommand(line);
                this.executeVCSCommandCommand.execute();
            }

            // the terminal is cleared only by the clear command (see UserFeedbackViewCli): the output of about,
            // help and preferences, printed directly on the console, stays visible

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
        this.running = false;
    }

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
