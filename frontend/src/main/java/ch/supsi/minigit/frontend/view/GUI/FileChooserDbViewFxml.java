package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.OpenRepositoryCommand;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class FileChooserDbViewFxml implements FileChooserInterface {

    private static final String LOAD_REPO_KEY = "repository.load.choose";

    private static FileChooserDbViewFxml myself;

    private MiniGitEventHandler model;
    private TranslationsEventHandler translationsModel;

    private Window owner;
    private Stage stage;

    @FXML
    private VBox dbChooserContainerPane;

    @FXML
    private Label enterLabel;

    @FXML
    private TextField nameRepoTextField;

    // the saved repositories (Q&A 8): choosing one writes its name in the text field
    @FXML
    private ListView<String> savedRepositoriesListView;

    @FXML
    private Button cancelButton;

    @FXML
    private Button loadButton;

    private FileChooserDbViewFxml(){}

    public static FileChooserDbViewFxml getInstance(){
        if (myself == null) {
            myself = new FileChooserDbViewFxml();

            try {
                URL fxmlUrl = FileChooserDbViewFxml.class.getResource("/filechooserdbview.fxml");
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
        this.model = model;
        this.translationsModel = model;
        this.createBehaviour(commands);
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        OpenRepositoryCommand command = (OpenRepositoryCommand) commands.get("openRepositoryCommand");

        this.loadButton.setOnAction( event -> {
            command.setRepositoryInfo(nameRepoTextField.getText());
            command.execute();
            this.close();
        });

        this.cancelButton.setOnAction(event -> this.close());

        this.savedRepositoriesListView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldName, newName) -> {
                    if (newName != null)
                        this.nameRepoTextField.setText(newName);
                });
    }

    private Stage createStage() {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(this.owner);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle(this.translationsModel.translate(LOAD_REPO_KEY));
        dialogStage.setScene(new Scene(this.dbChooserContainerPane));
        return dialogStage;
    }

    @Override
    public void initOwner(Window owner) {
        this.owner = owner;
    }

    @Override
    public Node getNode() {
        return this.dbChooserContainerPane;
    }

    @Override
    public void show() {
        this.update(); // rilegge le repo dal DB a ogni apertura

        if (this.stage == null)
            this.stage = this.createStage();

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
    public void update() {
        this.savedRepositoriesListView.setItems(FXCollections.observableArrayList(this.model.listSavedRepositories()));
    }
}
