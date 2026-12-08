package ch.supsi.minigit.frontend.view.CLI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.OpenRepositoryCommand;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class OpenRepositoryViewCli implements DialogView {

    private static final String LIST_QUESTION_KEY = "repository.open.question.list";

    private static final String NAME_QUESTION_KEY = "repository.open.question.name";

    private static final String PROMPT_END = "> ";

    private final CliConsoleInterface console;

    private RepositoryEventHandler repositoryModel;

    private TranslationsEventHandler translationsModel;

    private OpenRepositoryCommand openRepositoryCommand;

    private List<String> savedRepositories = List.of();

    @Inject
    protected OpenRepositoryViewCli(CliConsoleInterface console) {
        this.console = console;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.openRepositoryCommand = (OpenRepositoryCommand) commands.get("openRepositoryCommand");
        this.repositoryModel = model;
        this.translationsModel = model;
    }

    @Override
    public void show() {
        this.savedRepositories = this.repositoryModel.listSavedRepositories();
        this.printQuestion();

        Optional<String> answer = this.console.readLine();
        if (answer.isEmpty()) {
            this.console.println();
            return;
        }
        if (answer.get().isBlank()) {
            return;
        }

        this.openRepositoryCommand.setRepositoryInfo(this.chosenRepository(answer.get().trim()));
        this.openRepositoryCommand.execute();
    }

    @Override
    public void close() {
    }

    private void printQuestion() {
        if (this.savedRepositories.isEmpty()) {
            this.console.println(this.translationsModel.translate(NAME_QUESTION_KEY));
            this.console.print(PROMPT_END);
            return;
        }

        this.console.println(this.translationsModel.translate(LIST_QUESTION_KEY));
        for (int number = 1; number <= this.savedRepositories.size(); number++) {
            this.console.println(number + ". " + this.savedRepositories.get(number - 1));
        }
        this.console.print("[1-" + this.savedRepositories.size() + "]" + PROMPT_END);
    }

    private String chosenRepository(String answer) {
        try {
            int number = Integer.parseInt(answer);
            return number >= 1 && number <= this.savedRepositories.size() ? this.savedRepositories.get(number - 1) : answer;
        } catch (NumberFormatException e) {
            return answer;
        }
    }

}
