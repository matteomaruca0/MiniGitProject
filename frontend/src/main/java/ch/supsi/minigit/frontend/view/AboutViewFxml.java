package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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

    private static AboutViewFxml myself;

    private TranslationsEventHandler translationsModel;

    private Window owner;

    // created when the dialog is shown for the first time
    private Stage stage;

    @FXML
    private VBox aboutContainerPane;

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

    @Override
    public void update() {
        // TODO: get the application info (name, developers, release number and build date) from the model
    }

}
