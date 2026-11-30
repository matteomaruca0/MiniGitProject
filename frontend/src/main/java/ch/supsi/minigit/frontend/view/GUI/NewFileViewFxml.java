package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.NewFileCommand;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

// "New file..." of the edit menu and of the tool bar: the dialog asks the name of the new file immediately (user story 9)
public class NewFileViewFxml implements DialogFxView {

    private static final String TITLE_KEY = "action.newFile";

    private static NewFileViewFxml myself;

    private TranslationsEventHandler translationsModel;

    private Window owner;

    // created when the dialog is shown for the first time
    private Stage stage;

    @FXML
    private VBox newFileContainerPane;

    @FXML
    private Label fileNameLabel;

    @FXML
    private TextField fileNameTextField;

    @FXML
    private Button cancelButton;

    @FXML
    private Button createButton;

    private NewFileViewFxml() {}

    public static NewFileViewFxml getInstance() {
        if (myself == null) {
            myself = new NewFileViewFxml();

            try {
                URL fxmlUrl = NewFileViewFxml.class.getResource("/newfileview.fxml");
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
        this.createBehaviour(commands);
        this.translationsModel = model;
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        NewFileCommand newFileCommand = (NewFileCommand) commands.get("newFileCommand");

        // the backend checks the name (Q&A 12: every artifact has a name): an empty one is not even sent
        this.createButton.disableProperty().bind(this.fileNameTextField.textProperty().isEmpty());
        this.createButton.setOnAction(event -> {
            newFileCommand.setFileName(this.fileNameTextField.getText());
            newFileCommand.execute();
        });

        this.cancelButton.setOnAction(event -> this.close());
    }

    private Stage createStage() {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(this.owner);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle(this.translationsModel.translate(TITLE_KEY));
        dialogStage.setResizable(false);
        dialogStage.setScene(new Scene(this.newFileContainerPane));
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

        // every new file starts from an empty name
        this.fileNameTextField.clear();

        this.stage.show();
        this.stage.toFront();
        this.fileNameTextField.requestFocus();
    }

    @Override
    public void close() {
        if (this.stage != null) {
            this.stage.close();
        }
    }

    @Override
    public Node getNode() {
        return this.newFileContainerPane;
    }

    @Override
    public void update() {
        // nothing: the feedback of the new file goes to the feedback area
    }

}
