package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.NewRepositoryCommand;
import ch.supsi.minigit.frontend.command.SaveRepositoryAsCommand;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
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

public class SavRepositoryAsViewFxml implements DialogFxView{

    //Value for the translation
    private static final String INSERT_NEW_REPO_KEY = "action.newRepository";

    private static SavRepositoryAsViewFxml myself;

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


    private SavRepositoryAsViewFxml() {
    }

    public static SavRepositoryAsViewFxml getInstance(){
        if (myself == null){
            myself = new SavRepositoryAsViewFxml();

            try {
                URL fxmlUrl = SavRepositoryAsViewFxml.class.getResource("/saverepositoryasfxml.fxml");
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
            command.setRepositoryName(nameRepoTextField.getText());
            command.execute();
        });

        this.cancelButton.setOnAction(event -> this.close());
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
