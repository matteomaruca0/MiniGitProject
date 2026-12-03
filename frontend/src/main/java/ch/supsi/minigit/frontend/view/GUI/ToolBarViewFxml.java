package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.event.FileEditStateChangeEvent;
import ch.supsi.minigit.frontend.event.FileSelectedChangeEvent;
import ch.supsi.minigit.frontend.event.RepositoryChangeEvent;
import ch.supsi.minigit.frontend.event.snapshot.FileManagerState;
import ch.supsi.minigit.frontend.event.snapshot.RepositoryInfoState;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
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
        this.showRepository(RepositoryInfoState.none());
        this.showFileActions(FileManagerState.none());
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
//        // new is always enabled: the other actions need an open repository (Q&A 7: the GUI starts without one)
//        boolean openRepo = repositoryModel.isOpenRepo();
//
//        // save needs the name of the repository, given by save as: save as is enabled also for a repository that has one, like in a text editor
//        saveButton.setDisable(!openRepo || repositoryModel.getCurrentRepositoryName().isEmpty());
//        saveAsButton.setDisable(!openRepo);
//
//        // a new repository already has its main branch: branches and files can be created right away
//        newBranchButton.setDisable(!openRepo);
//        newFileButton.setDisable(!openRepo);
//
//        // the selected file can be edited, then saved or reset only in edit mode
//        boolean editMode = fileModel.getEditedFile().isPresent();
//        editFileButton.setDisable(fileModel.getSelectedFile().isEmpty() || editMode);
//        saveFileButton.setDisable(!editMode);
//        resetButton.setDisable(!editMode);
//
//        // a file is deleted only when it is selected (user story 12)
//        deleteFileButton.setDisable(fileModel.getSelectedFile().isEmpty());
    }

    public void onRepositoryChange(RepositoryChangeEvent event){
        RepositoryInfoState state = event.getState();

        this.showRepository(state);
    }

    public void onFileSelectedChange(FileSelectedChangeEvent event){
        FileManagerState state = event.getState();

        this.showFileActions(state);
    }

    public void onFileEditStateChange(FileEditStateChangeEvent event){
        FileManagerState state = event.getState();

        this.showFileActions(state);
    }

    private void showRepository(RepositoryInfoState state) {
        boolean openRepo = state.open();

        // save needs the name of the repository, given by save as
        this.saveButton.setDisable(!openRepo || state.name().isEmpty());
        this.saveAsButton.setDisable(!openRepo);

        // a new repository already has its main branch: branches and files can be created right away
        this.newBranchButton.setDisable(!openRepo);
        this.newFileButton.setDisable(!openRepo);
    }

    private void showFileActions(FileManagerState fileManagerState) {
        boolean noFileSelected = fileManagerState.selectedFile().isEmpty();
        boolean editMode = fileManagerState.editedFile().isPresent();

        // the selected file can be edited, then saved or reset only in edit mode
        this.editFileButton.setDisable(noFileSelected || editMode);
        this.saveFileButton.setDisable(!editMode);
        this.resetButton.setDisable(!editMode);

        // a file is deleted only when it is selected (user story 12)
        this.deleteFileButton.setDisable(noFileSelected);
    }

}
