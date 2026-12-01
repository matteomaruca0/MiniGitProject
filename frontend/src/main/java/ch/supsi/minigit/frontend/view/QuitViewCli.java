package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import com.google.inject.Inject;

import java.util.HashMap;
import java.util.Optional;

// quitting with unsaved changes in the CLI, like the dialog of the GUI: a question answered with y (quit without saving)
// or n (go back to the terminal); the answers are not translated, like the commands
public class QuitViewCli implements DialogView {

    private static final String YES = "y";

    private static final String NO = "n";

    private static final String PROMPT = "[" + YES + "/" + NO + "]> ";

    private final CliConsoleInterface console;

    private TranslationsEventHandler translationsModel;

    private Command confirmQuitCommand;

    // the single console of the CLI (see CliDiModule): the tests use their own console
    @Inject
    protected QuitViewCli(CliConsoleInterface console) {
        this.console = console;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.confirmQuitCommand = commands.get("confirmQuitCommand");
        this.translationsModel = model;
    }

    @Override
    public void update() {
        // the question is always the same: there is nothing to read from the model
    }

    @Override
    public void show() {
        this.console.println(this.translationsModel.translate("quit.question"));
        this.console.print(PROMPT);

        // asks the question until the answer is y or n
        for (Optional<String> answer = this.console.readLine(); answer.isPresent(); answer = this.console.readLine()) {
            String choice = answer.get().trim().toLowerCase();
            if (choice.equals(YES)) {
                this.confirmQuitCommand.execute();
                return;
            }
            if (choice.equals(NO)) {
                return;
            }

            this.console.println(this.translationsModel.translate("quit.error.invalidAnswer"));
            this.console.print(PROMPT);
        }

        // Ctrl+D does not end the line of the prompt; then the terminal reaches the end of the input too, and ends
        this.console.println();
    }

    @Override
    public void close() {
        // the question stays on the terminal: there is nothing to close
    }

}
