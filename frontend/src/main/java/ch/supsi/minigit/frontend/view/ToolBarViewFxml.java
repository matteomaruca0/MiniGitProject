package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ToolBar;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class ToolBarViewFxml implements ControlledFxView {

    private static ToolBarViewFxml myself;

    private RepositoryEventHandler repositoryModel;

    @FXML
    private ToolBar toolBar;
    @FXML
    private Button newButton;
    @FXML
    private Button saveButton;
    @FXML
    private Button saveAsButton;
    @FXML
    private Button newBranchButton;
    @FXML
    private Button newFileButton;
    @FXML
    private Button editFileButton;
    @FXML
    private Button saveFileButton;
    @FXML
    private Button deleteFileButton;
    @FXML
    private Button preferencesButton;

    private ToolBarViewFxml() {}

    public static ToolBarViewFxml getInstance() {
        if (myself == null) {
            myself = new ToolBarViewFxml();

            try {
                URL fxmlUrl = ToolBarViewFxml.class.getResource("/toolbar.fxml");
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
        this.repositoryModel = (RepositoryEventHandler) model;
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        // new
        //this.newButton.setOnAction(event -> commands.get("showNewRepoCommand").execute());
        this.newButton.setOnAction(event -> commands.get("newRepositoryCommand").execute());

        // save
        this.saveButton.setOnAction(event -> commands.get("saveRepositoryCommand").execute());
        this.saveAsButton.setOnAction(event -> commands.get("showSaveRepoAsCommand").execute());
    }

    @Override
    public Node getNode() {
        return this.toolBar;
    }

    @Override
    public void update() {
        // if needed...
        // get your data from the model
        // then update this view here
        System.out.println(this.getClass().getSimpleName() + " updated on..." + System.currentTimeMillis());

        saveAsButton.setDisable(!repositoryModel.isOpenRepo());

        if (repositoryModel.getCurrentRepositoryName().orElse(null) != null){
            saveAsButton.setDisable(true);
            saveButton.setDisable(false);
        } else {
            saveAsButton.setDisable(false);
            saveButton.setDisable(true);
        }

        //TODO da fare bene con l'observer perche ci sono vari stati OpenWithoutName(appena premuto newrepository (sbloccato solo saveAs)), OpenWithName(sbloccato solo Save)
    }

}
