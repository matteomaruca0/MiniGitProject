package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteCliCommandCommand;
import ch.supsi.minigit.frontend.model.AbstractModel;
import ch.supsi.minigit.frontend.model.CommandEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Scanner;

// the terminal of the CLI: it reads the command lines of the user and shows their output
public class TerminalViewCli implements ControlledCliView {

    // the prompt without an open repository, e.g. minigit>
    private static final String NO_REPOSITORY_PROMPT = "minigit";

    private static final String PROMPT_END = "> ";

    // ANSI escape codes: moves the cursor to the top left corner and clears the screen
    private static final String CLEAR_SCREEN = "\033[H\033[2J";

    private static TerminalViewCli myself;

    private final Scanner input;

    private final PrintStream output;

    private CommandEventHandler commandModel;

    private RepositoryEventHandler repositoryModel;

    private TranslationsEventHandler translationsModel;

    private ExecuteCliCommandCommand executeCliCommandCommand;

    // allows tests to use their own input and output
    protected TerminalViewCli(InputStream input, PrintStream output) {
        this.input = new Scanner(input);
        this.output = output;
    }

    public static TerminalViewCli getInstance() {
        if (myself == null) {
            myself = new TerminalViewCli(System.in, System.out);
        }

        return myself;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, AbstractModel model) {
        this.executeCliCommandCommand = (ExecuteCliCommandCommand) commands.get("executeCliCommandCommand");
        this.commandModel = (CommandEventHandler) model;
        this.repositoryModel = (RepositoryEventHandler) model;
        this.translationsModel = (TranslationsEventHandler) model;
    }

    @Override
    public void run() {
        // in the language of the preferences, applied at startup
        this.output.println(this.translationsModel.translate("cli.welcome"));
        this.printPrompt();

        while (this.input.hasNextLine()) {
            this.executeCliCommandCommand.setUserCommand(this.input.nextLine());
            this.executeCliCommandCommand.execute();

            // the prompt is printed after the output of the command, which can change the current branch (checkout)
            this.printPrompt();
        }

        // Ctrl+D does not end the line of the prompt: the shell of the user starts on a new line
        this.output.println();
    }

    @Override
    public void update() {
        // a terminal cannot be redrawn: the output of the current command follows the one of the previous commands
        if (this.commandModel.hasClearedOutput()) {
            this.output.print(CLEAR_SCREEN);
        }
        this.commandModel.getCurrentCommandOutput().forEach(this.output::println);
    }

    // e.g. minigit> without an open repository, myrepo(main)> for the repository myrepo on the branch main
    private void printPrompt() {
        String prompt = this.repositoryModel.getCurrentRepositoryName()
                .map(repository -> repository + this.repositoryModel.getCurrentBranchName()
                        .map(branch -> "(" + branch + ")")
                        .orElse(""))
                .orElse(NO_REPOSITORY_PROMPT);

        this.output.print(prompt + PROMPT_END);
        this.output.flush();
    }

}
