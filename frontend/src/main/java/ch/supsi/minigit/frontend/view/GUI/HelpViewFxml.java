package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.CommandEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

// the help in the GUI, opened by the help menu and by the help command: every command with its description
public class HelpViewFxml implements DialogFxView {

    private static final String TITLE_KEY = "action.help";

    private static HelpViewFxml myself;

    private CommandEventHandler commandModel;

    private TranslationsEventHandler translationsModel;

    private Window owner;

    // created when the dialog is shown for the first time
    private Stage stage;

    @FXML
    private VBox helpContainerPane;

    @FXML
    private TextArea helpTextArea;

    @FXML
    private Button closeButton;

    private HelpViewFxml() {}

    public static HelpViewFxml getInstance() {
        if (myself == null) {
            myself = new HelpViewFxml();

            try {
                URL fxmlUrl = HelpViewFxml.class.getResource("/helpview.fxml");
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
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.closeButton.setOnAction(event -> this.close());
        this.commandModel = model;
        this.translationsModel = model;
    }

    private Stage createStage() {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(this.owner);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle(this.translationsModel.translate(TITLE_KEY));
        dialogStage.setResizable(false);
        dialogStage.setScene(new Scene(this.helpContainerPane));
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

        this.build();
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
        return this.helpContainerPane;
    }

    private void build(){
        this.helpTextArea.setText(String.join("\n", this.commandModel.getHelp()));
    }

}
