package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.SavePreferencesCommand;
import ch.supsi.minigit.frontend.model.AbstractModel;
import ch.supsi.minigit.frontend.model.PreferencesEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class PreferencesViewFxml implements DialogFxView {

    // the supported values are shown with their translated name, e.g. preferences.language.en-US=English
    private static final String LANGUAGE_NAME_KEY_PREFIX = "preferences.language.";
    private static final String PERSISTENCE_NAME_KEY_PREFIX = "preferences.persistence.";

    private static PreferencesViewFxml myself;

    private PreferencesEventHandler preferencesModel;

    private TranslationsEventHandler translationsModel;

    private Window owner;

    // created when the dialog is shown for the first time
    private Stage stage;

    @FXML
    private VBox preferencesContainerPane;

    @FXML
    private Label languageLabel;

    @FXML
    private ComboBox<String> languageComboBox;

    @FXML
    private Label persistenceLabel;

    @FXML
    private ComboBox<String> persistenceComboBox;

    @FXML
    private Button cancelButton;

    @FXML
    private Button saveButton;

    private PreferencesViewFxml() {}

    public static PreferencesViewFxml getInstance() {
        if (myself == null) {
            myself = new PreferencesViewFxml();

            try {
                URL fxmlUrl = PreferencesViewFxml.class.getResource("/preferencesview.fxml");
                if (fxmlUrl != null) {
                    FXMLLoader fxmlLoader = FxmlLoaderFactory.create(fxmlUrl);
                    fxmlLoader.setController(myself);
                    fxmlLoader.load();
                }

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        return myself;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, AbstractModel model) {
        this.createBehaviour(commands);
        this.preferencesModel = (PreferencesEventHandler) model;
        this.translationsModel = (TranslationsEventHandler) model;
        this.showTranslatedNames(this.languageComboBox, LANGUAGE_NAME_KEY_PREFIX);
        this.showTranslatedNames(this.persistenceComboBox, PERSISTENCE_NAME_KEY_PREFIX);
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        SavePreferencesCommand command = (SavePreferencesCommand) commands.get("savePreferencesCommand");

        this.saveButton.setOnAction(event -> {
            command.setLanguage(this.languageComboBox.getValue());
            command.setPersistence(this.persistenceComboBox.getValue());
            command.execute();
        });

        // cancel only closes the dialog, like the window close button: the preferences are not touched
        this.cancelButton.setOnAction(event -> this.close());
    }

    private void showTranslatedNames(ComboBox<String> comboBox, String nameKeyPrefix) {
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(String value) {
                return value == null ? "" : translationsModel.translate(nameKeyPrefix + value);
            }

            @Override
            public String fromString(String name) {
                return comboBox.getItems().stream()
                        .filter(value -> this.toString(value).equals(name))
                        .findFirst()
                        .orElse(null);
            }
        });
    }

    private Stage createStage() {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(this.owner);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle(this.translationsModel.translate("preferences.title"));
        dialogStage.setResizable(false);
        dialogStage.setScene(new Scene(this.preferencesContainerPane));
        return dialogStage;
    }

    @Override
    public void initOwner(Window owner) {
        this.owner = owner;
    }

    @Override
    public void show() {
        if (this.stage == null) {
            this.stage = this.createStage();
        }

        this.stage.show();
        this.stage.toFront();
    }

    @Override
    public void close() {
        if (this.stage != null) {
            this.stage.close();
        }
    }

    @Override
    public Node getNode() {
        return this.preferencesContainerPane;
    }

    @Override
    public void update() {
        // get the current preferences from the model, then select them in the combo boxes
        this.languageComboBox.getItems().setAll(this.preferencesModel.getSupportedLanguages());
        this.languageComboBox.setValue(this.preferencesModel.getLanguage());

        this.persistenceComboBox.getItems().setAll(this.preferencesModel.getSupportedPersistences());
        this.persistenceComboBox.setValue(this.preferencesModel.getPersistence());
    }

}
