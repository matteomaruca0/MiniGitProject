package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.AboutEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

// the application info in the GUI, opened by the about menu and by the about command
public class AboutViewFxml implements DialogFxView {

    private static final String TITLE_KEY = "action.about";

    // a version with its build date, e.g. 1.0 (build del 24-09-2026 alle 13:43)
    private static final String VERSION_KEY = "about.versionWithBuildDate";

    private static AboutViewFxml myself;

    private AboutEventHandler aboutModel;

    private TranslationsEventHandler translationsModel;

    private Window owner;

    // created when the dialog is shown for the first time
    private Stage stage;

    @FXML
    private VBox aboutContainerPane;

    @FXML
    private Label applicationNameLabel;

    @FXML
    private Label developersLabel;

    @FXML
    private Label clientVersionLabel;

    @FXML
    private Label backendVersionLabel;

    @FXML
    private Button closeButton;

    private AboutViewFxml() {}

    public static AboutViewFxml getInstance() {
        if (myself == null) {
            myself = new AboutViewFxml();

            try {
                URL fxmlUrl = AboutViewFxml.class.getResource("/aboutview.fxml");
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
        this.aboutModel = model;
        this.translationsModel = model;
    }

    private Stage createStage() {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(this.owner);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle(this.translationsModel.translate(TITLE_KEY));
        dialogStage.setResizable(false);
        dialogStage.setScene(new Scene(this.aboutContainerPane));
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
        return this.aboutContainerPane;
    }

    private void build(){
        this.applicationNameLabel.setText(this.aboutModel.getApplicationName());
        this.developersLabel.setText(String.join("\n", this.aboutModel.getDevelopers()));
        this.clientVersionLabel.setText(
                this.translationsModel.translate(VERSION_KEY, this.aboutModel.getClientVersion(), this.aboutModel.getClientBuildDate()));
        this.backendVersionLabel.setText(
                this.translationsModel.translate(VERSION_KEY, this.aboutModel.getBackendVersion(), this.aboutModel.getBackendBuildDate()));
    }

}
