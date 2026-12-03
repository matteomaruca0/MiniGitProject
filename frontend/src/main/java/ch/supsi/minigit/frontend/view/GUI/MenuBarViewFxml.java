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
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class MenuBarViewFxml implements ControlledFxView {

    private static MenuBarViewFxml myself;

    @FXML
    private MenuBar menuBar;

    @FXML
    private Menu fileMenu;
    @FXML
    private Menu editMenu;
    @FXML
    private Menu helpMenu;

    @FXML
    private MenuItem newMenuItem;
    @FXML
    private MenuItem openMenuItem;
    @FXML
    private MenuItem saveMenuItem;
    @FXML
    private MenuItem saveAsMenuItem;
    @FXML
    private MenuItem quitMenuItem;
    @FXML
    private MenuItem newBranchMenuItem;
    @FXML
    private MenuItem newFileMenuItem;
    @FXML
    private MenuItem editFileMenuItem;
    @FXML
    private MenuItem saveFileMenuItem;
    @FXML
    private MenuItem resetFileMenuItem;
    @FXML
    private MenuItem deleteFileMenuItem;
    @FXML
    private MenuItem preferencesMenuItem;
    @FXML
    private MenuItem aboutMenuItem;
    @FXML
    private MenuItem helpMenuItem;

    private MenuBarViewFxml() {}

    public static MenuBarViewFxml getInstance() {
        if (myself == null) {
            myself = new MenuBarViewFxml();

            try {
                URL fxmlUrl = MenuBarViewFxml.class.getResource("/menubar.fxml");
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

        // the view is a singleton, initialized again by every application (e.g. in the tests): it starts from the model
        this.showRepository(RepositoryInfoState.none());
        this.showFileActions(FileManagerState.none());
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        // new
        this.newMenuItem.setOnAction(event -> commands.get("newRepositoryCommand").execute());

        //open
        this.openMenuItem.setOnAction(event -> commands.get("showOpenRepositoryCommand").execute());

        // save and save as: the same as the buttons of the tool bar
        this.saveMenuItem.setOnAction(event -> commands.get("saveRepositoryCommand").execute());
        this.saveAsMenuItem.setOnAction(event -> commands.get("showSaveRepoAsCommand").execute());

        // new branch: the same dialog as the new branch button of the tool bar
        this.newBranchMenuItem.setOnAction(event -> commands.get("showNewBranchCommand").execute());

        // quit: the same as the quit command and the close button of the window
        this.quitMenuItem.setOnAction(event -> commands.get("quitCommand").execute());

        // preferences
        this.preferencesMenuItem.setOnAction(event -> commands.get("showPreferencesCommand").execute());

        // help and about: the same dialogs as the help and about commands
        this.helpMenuItem.setOnAction(event -> commands.get("showHelpCommand").execute());
        this.aboutMenuItem.setOnAction(event -> commands.get("showAboutCommand").execute());

        // new file: the same dialog as the new file button of the tool bar
        this.newFileMenuItem.setOnAction(event -> commands.get("showNewFileCommand").execute());

        // edit, save and reset file: the same as the buttons of the tool bar and the context menu of the file manager
        this.editFileMenuItem.setOnAction(event -> commands.get("editFileCommand").execute());
        this.saveFileMenuItem.setOnAction(event -> commands.get("saveFileCommand").execute());
        this.resetFileMenuItem.setOnAction(event -> commands.get("resetFileCommand").execute());

        // delete file: the dialog asks to confirm first
        this.deleteFileMenuItem.setOnAction(event -> commands.get("showDeleteFileCommand").execute());

        // add event handlers for all necessary menu items
        // ...
    }

    @Override
    public Node getNode() {
        return this.menuBar;
    }

    @Override
    public void update() {}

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
        this.saveMenuItem.setDisable(!openRepo || state.name().isEmpty());
        this.saveAsMenuItem.setDisable(!openRepo);

        // a new repository already has its main branch: branches and files can be created right away
        this.newBranchMenuItem.setDisable(!openRepo);
        this.newFileMenuItem.setDisable(!openRepo);
    }

    private void showFileActions(FileManagerState fileManagerState) {
        boolean noFileSelected = fileManagerState.selectedFile().isEmpty();
        boolean editMode = fileManagerState.editedFile().isPresent();

        // the selected file can be edited, then saved or reset only in edit mode
        this.editFileMenuItem.setDisable(noFileSelected || editMode);
        this.saveFileMenuItem.setDisable(!editMode);
        this.resetFileMenuItem.setDisable(!editMode);

        // a file is deleted only when it is selected (user story 12)
        this.deleteFileMenuItem.setDisable(noFileSelected);
    }

}
