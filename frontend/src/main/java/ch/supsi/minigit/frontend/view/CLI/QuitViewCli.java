package ch.supsi.minigit.frontend.view.CLI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.util.HashMap;
import java.util.Optional;

public class QuitViewCli implements DialogView {

    private static final String YES = "y";

    private static final String NO = "n";

    private static final String PROMPT = "[" + YES + "/" + NO + "]> ";

    private final CliConsoleInterface console;

    private TranslationsEventHandler translationsModel;

    private Command confirmQuitCommand;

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
    public void show() {
        this.console.println(this.translationsModel.translate("quit.question"));
        this.console.print(PROMPT);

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

        this.console.println();
    }

    @Override
    public void close() {
    }

}
