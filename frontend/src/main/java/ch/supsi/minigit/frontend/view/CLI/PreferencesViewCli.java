package ch.supsi.minigit.frontend.view.CLI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.SavePreferencesCommand;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.PreferencesEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class PreferencesViewCli implements DialogView {

    private final CliConsoleInterface console;

    private PreferencesEventHandler preferencesModel;

    private TranslationsEventHandler translationsModel;

    private SavePreferencesCommand savePreferencesCommand;

    private String language;

    private List<String> supportedLanguages = List.of();

    private String persistence;

    private List<String> supportedPersistences = List.of();

    @Inject
    protected PreferencesViewCli(CliConsoleInterface console) {
        this.console = console;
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
    }

    private Optional<String> ask(String questionKey, List<String> values, String currentValue) {
        this.printQuestion(questionKey, values, currentValue);

        for (Optional<String> answer = this.console.readLine(); answer.isPresent(); answer = this.console.readLine()) {
            Optional<String> value = this.chosenValue(answer.get(), values, currentValue);
            if (value.isPresent()) {
                return value;
            }

            this.console.println(this.translationsModel.translate("preferences.error.invalidChoice", values.size()));
            this.printQuestion(questionKey, values, currentValue);
        }

        this.console.println();
        return Optional.empty();
    }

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
        this.language = this.preferencesModel.getLanguage();
        this.supportedLanguages = this.preferencesModel.getSupportedLanguages();
        this.persistence = this.preferencesModel.getPersistence();
        this.supportedPersistences = this.preferencesModel.getSupportedPersistences();
    }

}
