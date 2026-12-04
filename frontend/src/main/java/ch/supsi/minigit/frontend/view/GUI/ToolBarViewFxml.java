package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.event.FileEditStateChangeEvent;
import ch.supsi.minigit.frontend.event.FileSelectedChangeEvent;
import ch.supsi.minigit.frontend.event.RepositoryChangeEvent;
import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ToolBar;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class ToolBarViewFxml implements ControlledFxView {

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

    // the FXML is loaded with the translations of the language in the preferences, so that it can use %key texts
    @Inject
    protected ToolBarViewFxml(TranslationsEventHandler translations) {
        try {
            URL fxmlUrl = ToolBarViewFxml.class.getResource("/toolbar.fxml");
            if (fxmlUrl != null) {
                FXMLLoader fxmlLoader = FxmlLoaderFactory.create(fxmlUrl, translations);
                fxmlLoader.setController(this);
                fxmlLoader.load();
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.createBehaviour(commands);
        this.repositoryModel = model;
        this.fileModel = model;
        this.showRepository();
        this.showFileActions();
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

    public void onRepositoryChange(RepositoryChangeEvent event){
        this.showRepository();
    }

    public void onFileSelectedChange(FileSelectedChangeEvent event){
        this.showFileActions();
    }

    public void onFileEditStateChange(FileEditStateChangeEvent event){
        this.showFileActions();
    }

    private void showRepository() {
        boolean openRepo = repositoryModel.isOpenRepo();

        // save needs the name of the repository, given by save as
        this.saveButton.setDisable(!openRepo || repositoryModel.getCurrentRepositoryName().isEmpty());
        this.saveAsButton.setDisable(!openRepo);

        // a new repository already has its main branch: branches and files can be created right away
        this.newBranchButton.setDisable(!openRepo);
        this.newFileButton.setDisable(!openRepo);
    }

    private void showFileActions() {
        boolean noFileSelected = fileModel.getSelectedFile().isEmpty();
        boolean editMode = fileModel.getEditedFile().isPresent();

        // the selected file can be edited, then saved or reset only in edit mode
        this.editFileButton.setDisable(noFileSelected || editMode);
        this.saveFileButton.setDisable(!editMode);
        this.resetButton.setDisable(!editMode);

        // a file is deleted only when it is selected (user story 12)
        this.deleteFileButton.setDisable(noFileSelected);
    }

}
