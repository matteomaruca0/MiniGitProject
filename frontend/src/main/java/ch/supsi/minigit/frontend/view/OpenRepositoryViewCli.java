package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.OpenRepositoryCommand;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

// open repository in the CLI, like the chooser of the GUI (Q&A 8): the saved repositories numbered, the user types the
// number of one or its name/path; with the file system there is no list, the user types the path of the file.
// Nothing goes back to the terminal without opening anything, like closing the chooser
public class OpenRepositoryViewCli implements DialogView {

    private static final String LIST_QUESTION_KEY = "repository.open.question.list";

    private static final String NAME_QUESTION_KEY = "repository.open.question.name";

    private static final String PROMPT_END = "> ";

    private static OpenRepositoryViewCli myself;

    private final CliConsoleInterface console;

    private RepositoryEventHandler repositoryModel;

    private TranslationsEventHandler translationsModel;

    private OpenRepositoryCommand openRepositoryCommand;

    // the saved repositories, read from the model when the question is shown
    private List<String> savedRepositories = List.of();

    // allows tests to use their own console
    protected OpenRepositoryViewCli(CliConsoleInterface console) {
        this.console = console;
    }

    public static OpenRepositoryViewCli getInstance() {
        if (myself == null) {
            myself = new OpenRepositoryViewCli(CliConsole.getInstance());
        }

        return myself;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.openRepositoryCommand = (OpenRepositoryCommand) commands.get("openRepositoryCommand");
        this.repositoryModel = model;
        this.translationsModel = model;
    }

    @Override
    public void update() {
        // the repositories saved since the last time are listed too
        this.savedRepositories = this.repositoryModel.listSavedRepositories();
    }

    @Override
    public void show() {
        this.printQuestion();

        Optional<String> answer = this.console.readLine();
        if (answer.isEmpty()) {
            // Ctrl+D does not end the line of the prompt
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
        // the question stays on the terminal: there is nothing to close
    }

    // e.g. 1. myrepo, then the prompt [1-2]>; only the prompt > without saved repositories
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

    // the saved repository of the number typed by the user, otherwise what the user typed is its name/path:
    // a wrong one is not found by the backend, which gives the feedback of the error
    private String chosenRepository(String answer) {
        try {
            int number = Integer.parseInt(answer);
            return number >= 1 && number <= this.savedRepositories.size() ? this.savedRepositories.get(number - 1) : answer;
        } catch (NumberFormatException e) {
            return answer;
        }
    }

}
