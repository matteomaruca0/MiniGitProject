package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.SaveRepositoryAsCommand;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;

import java.util.HashMap;
import java.util.Optional;

// save repository as in the CLI, like the dialog of the GUI: the user types the name of the repository (its path with the
// file system); a repository already saved there is replaced only if the user confirms it with y, n asks another name.
// Nothing goes back to the terminal without saving, like closing the dialog; the answers y and n are not translated
public class SaveRepositoryAsViewCli implements DialogView {

    private static final String QUESTION_KEY = "repository.saveAs.question";

    private static final String OVERWRITE_KEY = "repository.overwrite.confirm";

    private static final String INVALID_ANSWER_KEY = "repository.overwrite.invalidAnswer";

    private static final String YES = "y";

    private static final String NO = "n";

    private static final String PROMPT = "> ";

    private static final String CONFIRM_PROMPT = "[" + YES + "/" + NO + "]> ";

    private static SaveRepositoryAsViewCli myself;

    private final CliConsoleInterface console;

    private RepositoryEventHandler repositoryModel;

    private TranslationsEventHandler translationsModel;

    private SaveRepositoryAsCommand saveRepositoryAsCommand;

    // allows tests to use their own console
    protected SaveRepositoryAsViewCli(CliConsoleInterface console) {
        this.console = console;
    }

    public static SaveRepositoryAsViewCli getInstance() {
        if (myself == null) {
            myself = new SaveRepositoryAsViewCli(CliConsole.getInstance());
        }

        return myself;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.saveRepositoryAsCommand = (SaveRepositoryAsCommand) commands.get("saveRepositoryAsCommand");
        this.repositoryModel = model;
        this.translationsModel = model;
    }

    @Override
    public void update() {
        // the question is always the same: there is nothing to read from the model
    }

    @Override
    public void show() {
        // asks the name until the user saves or goes back
        while (true) {
            Optional<String> name = this.askName();
            if (name.isEmpty()) {
                return;
            }

            // a repository already saved there is replaced only if the user confirms it
            boolean exists = this.repositoryModel.repositoryExists(name.get());
            if (exists) {
                Optional<Boolean> overwrite = this.confirmOverwrite(name.get());
                if (overwrite.isEmpty()) {
                    return;
                }
                if (!overwrite.get()) {
                    continue;
                }
            }

            this.saveRepositoryAsCommand.setRepositoryName(name.get());
            this.saveRepositoryAsCommand.setOverwrite(exists);
            this.saveRepositoryAsCommand.execute();
            return;
        }
    }

    @Override
    public void close() {
        // the question stays on the terminal: there is nothing to close
    }

    // the name typed by the user, empty if nothing is typed or at the end of the input
    private Optional<String> askName() {
        this.console.println(this.translationsModel.translate(QUESTION_KEY));
        this.console.print(PROMPT);

        Optional<String> answer = this.console.readLine();
        if (answer.isEmpty()) {
            // Ctrl+D does not end the line of the prompt
            this.console.println();
        }

        return answer.map(String::trim).filter(name -> !name.isEmpty());
    }

    // true to overwrite (y), false to choose another name (n), empty at the end of the input
    private Optional<Boolean> confirmOverwrite(String name) {
        this.console.println(this.translationsModel.translate(OVERWRITE_KEY, name));
        this.console.print(CONFIRM_PROMPT);

        // asks the question until the answer is y or n
        for (Optional<String> answer = this.console.readLine(); answer.isPresent(); answer = this.console.readLine()) {
            String choice = answer.get().trim().toLowerCase();
            if (choice.equals(YES) || choice.equals(NO)) {
                return Optional.of(choice.equals(YES));
            }

            this.console.println(this.translationsModel.translate(INVALID_ANSWER_KEY));
            this.console.print(CONFIRM_PROMPT);
        }

        this.console.println();
        return Optional.empty();
    }

}
