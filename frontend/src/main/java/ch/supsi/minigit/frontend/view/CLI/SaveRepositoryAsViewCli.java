package ch.supsi.minigit.frontend.view.CLI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.SaveRepositoryAsCommand;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.util.HashMap;
import java.util.Optional;

public class SaveRepositoryAsViewCli implements DialogView {

    private static final String QUESTION_KEY = "repository.saveAs.question";

    private static final String OVERWRITE_KEY = "repository.overwrite.confirm";

    private static final String INVALID_ANSWER_KEY = "repository.overwrite.invalidAnswer";

    private static final String YES = "y";

    private static final String NO = "n";

    private static final String PROMPT = "> ";

    private static final String CONFIRM_PROMPT = "[" + YES + "/" + NO + "]> ";

    private final CliConsoleInterface console;

    private RepositoryEventHandler repositoryModel;

    private TranslationsEventHandler translationsModel;

    private SaveRepositoryAsCommand saveRepositoryAsCommand;

    @Inject
    protected SaveRepositoryAsViewCli(CliConsoleInterface console) {
        this.console = console;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.saveRepositoryAsCommand = (SaveRepositoryAsCommand) commands.get("saveRepositoryAsCommand");
        this.repositoryModel = model;
        this.translationsModel = model;
    }

    @Override
    public void show() {
        if (!repositoryModel.isOpenRepo()) {
            this.saveRepositoryAsCommand.execute();
            return;
        }

        // asks the name until the user saves or goes back
        while (true) {
            Optional<String> name = this.askName();
            if (name.isEmpty()) {
                return;
            }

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
    }

    private Optional<String> askName() {
        this.console.println(this.translationsModel.translate(QUESTION_KEY));
        this.console.print(PROMPT);

        Optional<String> answer = this.console.readLine();
        if (answer.isEmpty()) {
            this.console.println();
        }

        return answer.map(String::trim).filter(name -> !name.isEmpty());
    }

    private Optional<Boolean> confirmOverwrite(String name) {
        this.console.println(this.translationsModel.translate(OVERWRITE_KEY, name));
        this.console.print(CONFIRM_PROMPT);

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
