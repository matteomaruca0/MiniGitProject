package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.SaveRepositoryAsCommand;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class SavRepositoryAsDbViewFxml implements SaveRepositoryAsInterface {

    //Value for the translation
    private static final String INSERT_NEW_REPO_KEY = "action.newRepository";

    private static SavRepositoryAsDbViewFxml myself;

    private RepositoryEventHandler repositoryModel;
    private TranslationsEventHandler translationModel;

    private Window owner;

    private Stage stage;

    @FXML
    private VBox newRepoContainerPane;

    @FXML
    private Label enterLabel; //Enter the name...

    @FXML
    private TextField nameRepoTextField;

    @FXML
    private Button cancelButton;

    @FXML
    private Button makeRepoButton;


    private SavRepositoryAsDbViewFxml() {
    }

    public static SavRepositoryAsDbViewFxml getInstance(){
        if (myself == null){
            myself = new SavRepositoryAsDbViewFxml();

            try {
                URL fxmlUrl = SavRepositoryAsDbViewFxml.class.getResource("/saverepositoryasdbview.fxml");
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
        this.repositoryModel = model;
        this.translationModel = model;
    }

    private void createBehaviour(HashMap<String, Command> commands){
        SaveRepositoryAsCommand command = (SaveRepositoryAsCommand) commands.get("saveRepositoryAsCommand");

        this.makeRepoButton.setOnAction(event -> {
            String repositoryName = nameRepoTextField.getText();

            // a repository already saved with that name is replaced only if the user confirms it
            boolean exists = this.repositoryModel.repositoryExists(repositoryName);
            if (exists && !this.confirmOverwrite(repositoryName))
                return;

            command.setRepositoryName(repositoryName);
            command.setOverwrite(exists);
            command.execute();
        });

        this.cancelButton.setOnAction(event -> this.close());
    }

    private boolean confirmOverwrite(String repositoryName) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                this.translationModel.translate("repository.overwrite.confirm", repositoryName),
                ButtonType.YES, ButtonType.NO);
        alert.initOwner(this.stage);
        alert.setTitle(this.translationModel.translate("repository.overwrite.title"));
        alert.setHeaderText(null);
        return alert.showAndWait().filter(ButtonType.YES::equals).isPresent();
    }

    private Stage createStage() {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(this.owner);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle(this.translationModel.translate(INSERT_NEW_REPO_KEY));
        dialogStage.setResizable(false);
        dialogStage.setScene(new Scene(this.newRepoContainerPane));
        return dialogStage;
    }

    @Override
    public void initOwner(Window owner) {
        this.owner = owner;
    }

    @Override
    public void show() {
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
    public Node getNode() {
        return this.newRepoContainerPane;
    }

    @Override
    public void update() {
        //Nothing
    }
}
