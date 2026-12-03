package ch.supsi.minigit.frontend.view.CLI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.SavePreferencesCommand;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.PreferencesEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import ch.supsi.minigit.frontend.view.DialogView;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

// the preferences in the CLI, like the dialog of the GUI: a question for the language and one for the persistence,
// answered with the number of a supported value
public class PreferencesViewCli implements DialogView {

    private static PreferencesViewCli myself;

    private final CliConsoleInterface console;

    private PreferencesEventHandler preferencesModel;

    private TranslationsEventHandler translationsModel;

    private SavePreferencesCommand savePreferencesCommand;

    // the preferences asked by the questions, read from the model when they are shown
    private String language;

    private List<String> supportedLanguages = List.of();

    private String persistence;

    private List<String> supportedPersistences = List.of();

    // allows tests to use their own console
    protected PreferencesViewCli(CliConsoleInterface console) {
        this.console = console;
    }

    public static PreferencesViewCli getInstance() {
        if (myself == null) {
            myself = new PreferencesViewCli(CliConsole.getInstance());
        }

        return myself;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.savePreferencesCommand = (SavePreferencesCommand) commands.get("savePreferencesCommand");
        this.preferencesModel = model;
        this.translationsModel = model;
    }

    @Override
    public void show() {
        this.build();
        // the end of the input (Ctrl+D) before the last answer saves nothing, like closing the dialog
        Optional<String> chosenLanguage = this.ask("preferences.question.language", this.supportedLanguages, this.language);
        if (chosenLanguage.isEmpty()) {
            return;
        }

        Optional<String> chosenPersistence = this.ask("preferences.question.persistence", this.supportedPersistences, this.persistence);
        if (chosenPersistence.isEmpty()) {
            return;
        }

        this.savePreferencesCommand.setLanguage(chosenLanguage.get());
        this.savePreferencesCommand.setPersistence(chosenPersistence.get());
        this.savePreferencesCommand.execute();
    }

    @Override
    public void close() {
        // the questions stay on the terminal: there is nothing to close
    }

    // asks the question until the answer is valid; empty at the end of the input
    private Optional<String> ask(String questionKey, List<String> values, String currentValue) {
        this.printQuestion(questionKey, values, currentValue);

        for (Optional<String> answer = this.console.readLine(); answer.isPresent(); answer = this.console.readLine()) {
            Optional<String> value = this.chosenValue(answer.get(), values, currentValue);
            if (value.isPresent()) {
                return value;
            }

            // a wrong answer asks the question again
            this.console.println(this.translationsModel.translate("preferences.error.invalidChoice", values.size()));
            this.printQuestion(questionKey, values, currentValue);
        }

        // Ctrl+D does not end the line of the prompt
        this.console.println();
        return Optional.empty();
    }

    // e.g. 1. en-US (current), then the prompt [1-2]>
    private void printQuestion(String questionKey, List<String> values, String currentValue) {
        this.console.println(this.translationsModel.translate(questionKey));

        for (int number = 1; number <= values.size(); number++) {
            String value = values.get(number - 1);
            String option = number + ". " + value;
            this.console.println(value.equals(currentValue)
                    ? option + " " + this.translationsModel.translate("preferences.current")
                    : option);
        }

        this.console.print("[1-" + values.size() + "]> ");
    }

    // the value of the number typed by the user, the current value if nothing is typed, empty for a wrong answer;
    // there is always a current value: the backend replaces the missing ones with the defaults
    private Optional<String> chosenValue(String answer, List<String> values, String currentValue) {
        if (answer.isBlank()) {
            return Optional.of(currentValue);
        }

        try {
            int number = Integer.parseInt(answer.trim());
            return number >= 1 && number <= values.size() ? Optional.of(values.get(number - 1)) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private void build(){
        // get the current preferences from the model, like the combo boxes of the dialog
        this.language = this.preferencesModel.getLanguage();
        this.supportedLanguages = this.preferencesModel.getSupportedLanguages();
        this.persistence = this.preferencesModel.getPersistence();
        this.supportedPersistences = this.preferencesModel.getSupportedPersistences();
    }

}
