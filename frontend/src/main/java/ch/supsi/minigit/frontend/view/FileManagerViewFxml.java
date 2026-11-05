package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.SelectFileCommand;
import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseButton;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class FileManagerViewFxml implements ControlledFxView {

    private static FileManagerViewFxml myself;

    private TranslationsEventHandler translationsModel;

    private FileEventHandler fileModel;

    private SelectFileCommand selectFileCommand;

    // true while update() shows the files and the selection of the model: these changes are not a selection of the user
    private boolean updating;

    // the selection is kept in the model: the file actions work on the selected file
    private final ChangeListener<String> selectionListener = (observable, previous, selected) -> {
        if (!this.updating) {
            this.selectFileCommand.setFileName(selected);
            this.selectFileCommand.execute();
        }
    };

    @FXML
    private ListView<String> fileManagerView;

    private ContextMenu contextMenu;

    private MenuItem editMenuItem;

    private MenuItem saveMenuItem;

    private MenuItem resetMenuItem;

    private MenuItem deleteMenuItem;

    private FileManagerViewFxml() {
        // the texts are set in initialize(), when the model with the translations is available
        this.editMenuItem = new MenuItem();
        this.saveMenuItem = new MenuItem();
        this.resetMenuItem = new MenuItem();
        this.deleteMenuItem = new MenuItem();

        this.contextMenu = new ContextMenu();
        this.contextMenu.getItems().addAll(
                this.editMenuItem,
                this.saveMenuItem,
                this.resetMenuItem,
                this.deleteMenuItem
        );
    }

    public static FileManagerViewFxml getInstance() {
        if (myself == null) {
            myself = new FileManagerViewFxml();

            try {
                URL fxmlUrl = FileManagerViewFxml.class.getResource("/filemanagerview.fxml");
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
        this.fileModel = model;
        this.translateContextMenu();
        this.update();
    }

    private void translateContextMenu() {
        this.editMenuItem.setText(this.translationsModel.translate("fileManager.edit"));
        this.saveMenuItem.setText(this.translationsModel.translate("fileManager.save"));
        this.resetMenuItem.setText(this.translationsModel.translate("fileManager.reset"));
        this.deleteMenuItem.setText(this.translationsModel.translate("fileManager.delete"));
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        // select file: the view is a singleton, initialized again by every application (e.g. in the tests), the listener is added once
        this.selectFileCommand = (SelectFileCommand) commands.get("selectFileCommand");
        this.fileManagerView.getSelectionModel().selectedItemProperty().removeListener(this.selectionListener);
        this.fileManagerView.getSelectionModel().selectedItemProperty().addListener(this.selectionListener);

        // edit file: with a double click or with the context menu, the same as the edit file menu item
        Command editFileCommand = commands.get("editFileCommand");
        this.fileManagerView.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                String selected = fileManagerView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    editFileCommand.execute();
                }
            }
        });
        this.editMenuItem.setOnAction(event -> editFileCommand.execute());

        // save and reset file: the same as the save and reset file menu items
        this.saveMenuItem.setOnAction(event -> commands.get("saveFileCommand").execute());
        this.resetMenuItem.setOnAction(event -> commands.get("resetFileCommand").execute());

        this.fileManagerView.setCellFactory(listView -> {
            ListCell<String> cell = new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    // the edited file with unsaved edits is marked with an asterisk (user story 13)
                    if (empty) {
                        setText(null);
                    } else {
                        boolean unsaved = item.equals(fileModel.getEditedFile().orElse(null)) && fileModel.hasUnsavedEdits();
                        setText(unsaved ? item + " *" : item);
                    }
                }
            };

            cell.setOnContextMenuRequested(e -> {
                // the file actions are only for a file, not for the empty rows of the list
                if (cell.isEmpty()) {
                    contextMenu.hide();
                } else if (contextMenu.isShowing()) {
                    contextMenu.hide();
                } else {
                    contextMenu.show(cell, e.getScreenX(), e.getScreenY());
                }
            });

            return cell;
        });

        // TODO #56: the context menu items execute the same commands as the file items of the edit menu,
        //  e.g. this.deleteMenuItem.setOnAction(event -> commands.get("deleteFileCommand").execute())
    }

    @Override
    public Node getNode() {
        return this.fileManagerView;
    }

    @Override
    public void update() {
        // the files of the current branch as the backend has them now, after every change of the GUI or of the command line
        this.updating = true;
        try {
            this.fileManagerView.getItems().setAll(this.fileModel.getCurrentBranchFiles());
            // the asterisk of the edited file may have changed, also when the files have not
            this.fileManagerView.refresh();
            this.fileModel.getSelectedFile().ifPresentOrElse(
                    this.fileManagerView.getSelectionModel()::select,
                    this.fileManagerView.getSelectionModel()::clearSelection
            );
        } finally {
            this.updating = false;
        }

        // the file actions are enabled only when a file is selected (user stories 10 and 12),
        // save and reset only in edit mode
        boolean noFileSelected = this.fileModel.getSelectedFile().isEmpty();
        boolean editMode = this.fileModel.getEditedFile().isPresent();
        this.editMenuItem.setDisable(noFileSelected || editMode);
        this.saveMenuItem.setDisable(!editMode);
        this.resetMenuItem.setDisable(!editMode);
        this.deleteMenuItem.setDisable(noFileSelected);
    }
}
