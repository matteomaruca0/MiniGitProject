package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.event.FileEditStateChangeEvent;
import ch.supsi.minigit.frontend.event.FileSelectedChangeEvent;
import ch.supsi.minigit.frontend.event.RepositoryChangeEvent;
import ch.supsi.minigit.frontend.model.ApplicationEventHandler;
import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import com.google.inject.Inject;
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

    private RepositoryEventHandler repositoryModel;

    private FileEventHandler fileModel;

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

    @Inject
    protected MenuBarViewFxml(TranslationsEventHandler translations) {
        try {
            URL fxmlUrl = MenuBarViewFxml.class.getResource("/menubar.fxml");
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
        this.fileModel = model;
        this.repositoryModel = model;
        this.showRepository();
        this.showFileActions();
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        this.newMenuItem.setOnAction(event -> commands.get("newRepositoryCommand").execute());

        this.openMenuItem.setOnAction(event -> commands.get("showOpenRepositoryCommand").execute());

        this.saveMenuItem.setOnAction(event -> commands.get("saveRepositoryCommand").execute());
        this.saveAsMenuItem.setOnAction(event -> commands.get("showSaveRepoAsCommand").execute());

        this.newBranchMenuItem.setOnAction(event -> commands.get("showNewBranchCommand").execute());

        this.quitMenuItem.setOnAction(event -> commands.get("quitCommand").execute());

        this.preferencesMenuItem.setOnAction(event -> commands.get("showPreferencesCommand").execute());

        this.helpMenuItem.setOnAction(event -> commands.get("showHelpCommand").execute());
        this.aboutMenuItem.setOnAction(event -> commands.get("showAboutCommand").execute());

        this.newFileMenuItem.setOnAction(event -> commands.get("showNewFileCommand").execute());

        this.editFileMenuItem.setOnAction(event -> commands.get("editFileCommand").execute());
        this.saveFileMenuItem.setOnAction(event -> commands.get("saveFileCommand").execute());
        this.resetFileMenuItem.setOnAction(event -> commands.get("resetFileCommand").execute());

        this.deleteFileMenuItem.setOnAction(event -> commands.get("showDeleteFileCommand").execute());
    }

    @Override
    public Node getNode() {
        return this.menuBar;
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

        this.saveMenuItem.setDisable(!openRepo || repositoryModel.getCurrentRepositoryName().isEmpty());
        this.saveAsMenuItem.setDisable(!openRepo);

        this.newBranchMenuItem.setDisable(!openRepo);
        this.newFileMenuItem.setDisable(!openRepo);
    }

    private void showFileActions() {
        boolean noFileSelected = fileModel.getSelectedFile().isEmpty();
        boolean editMode = fileModel.getEditedFile().isPresent();

        this.editFileMenuItem.setDisable(noFileSelected || editMode);
        this.saveFileMenuItem.setDisable(!editMode);
        this.resetFileMenuItem.setDisable(!editMode);

        this.deleteFileMenuItem.setDisable(noFileSelected);
    }

}
