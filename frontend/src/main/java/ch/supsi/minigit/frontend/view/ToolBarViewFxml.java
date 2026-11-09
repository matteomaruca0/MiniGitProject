package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.FileEventHandler;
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

    private FileEventHandler fileModel;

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
    private Button resetButton;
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
        this.repositoryModel = model;
        this.fileModel = model;
        // the view is a singleton, initialized again by every application (e.g. in the tests): it starts from the model
        this.update();
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        // new
        //this.newButton.setOnAction(event -> commands.get("showNewRepoCommand").execute());
        this.newButton.setOnAction(event -> commands.get("newRepositoryCommand").execute());

        //branch
        this.newBranchButton.setOnAction(event -> commands.get("showNewBranchCommand").execute());

        // save
        this.saveButton.setOnAction(event -> commands.get("saveRepositoryCommand").execute());
        this.saveAsButton.setOnAction(event -> commands.get("showSaveRepoAsCommand").execute());

        // new file: the dialog asks its name
        this.newFileButton.setOnAction(event -> commands.get("showNewFileCommand").execute());

        // edit, save and reset file: the same as the items of the edit menu and of the context menu of the file manager
        this.editFileButton.setOnAction(event -> commands.get("editFileCommand").execute());
        this.saveFileButton.setOnAction(event -> commands.get("saveFileCommand").execute());
        this.resetButton.setOnAction(event -> commands.get("resetFileCommand").execute());

        // delete file: the dialog asks to confirm first
        this.deleteFileButton.setOnAction(event -> commands.get("showDeleteFileCommand").execute());
    }

    @Override
    public Node getNode() {
        return this.toolBar;
    }

    @Override
    public void update() {
        // a file is created in the current branch of the open repository (Q&A 7: the GUI starts without one)
        newFileButton.setDisable(!repositoryModel.isOpenRepo());

        // the selected file can be edited, then saved or reset only in edit mode
        boolean editMode = fileModel.getEditedFile().isPresent();
        editFileButton.setDisable(fileModel.getSelectedFile().isEmpty() || editMode);
        saveFileButton.setDisable(!editMode);
        resetButton.setDisable(!editMode);

        // a file is deleted only when it is selected (user story 12)
        deleteFileButton.setDisable(fileModel.getSelectedFile().isEmpty());

        if (repositoryModel.isOpenRepo()){
            if (repositoryModel.getCurrentRepositoryName().orElse(null) != null){
                saveAsButton.setDisable(true);
                saveButton.setDisable(false);
                newBranchButton.setDisable(false);
            } else {
                saveAsButton.setDisable(false);
                saveButton.setDisable(true);
                newBranchButton.setDisable(true);
            }
        }

        //TODO da fare bene con l'observer perche ci sono vari stati OpenWithoutName(appena premuto newrepository (sbloccato solo saveAs)), OpenWithName(sbloccato solo Save)
    }

}
