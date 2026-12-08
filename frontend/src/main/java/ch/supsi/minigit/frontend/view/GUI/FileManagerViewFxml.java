package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.SelectFileCommand;
import ch.supsi.minigit.frontend.event.FileEditStateChangeEvent;
import ch.supsi.minigit.frontend.event.FileListChangeEvent;
import ch.supsi.minigit.frontend.event.FileSelectedChangeEvent;
import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import com.google.inject.Inject;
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
import java.util.List;
import java.util.Optional;

public class FileManagerViewFxml implements ControlledFxView {


    private TranslationsEventHandler translationsModel;

    private FileEventHandler fileModel;

    private SelectFileCommand selectFileCommand;

    private boolean updating;

    private final ChangeListener<String> selectionListener = (observable, previous, selected) -> {
        if (!this.updating) {
            this.selectFileCommand.setFileName(selected);
            this.selectFileCommand.execute();
            this.showSelectedFile();
        }
    };

    @FXML
    private ListView<String> fileManagerView;

    private ContextMenu contextMenu;

    private MenuItem editMenuItem;

    private MenuItem saveMenuItem;

    private MenuItem resetMenuItem;

    private MenuItem deleteMenuItem;

    @Inject
    protected FileManagerViewFxml(TranslationsEventHandler translations) {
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

        try {
            URL fxmlUrl = FileManagerViewFxml.class.getResource("/filemanagerview.fxml");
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
        this.translationsModel = model;
        this.fileModel = model;
        this.translateContextMenu();
    }

    private void translateContextMenu() {
        this.editMenuItem.setText(this.translationsModel.translate("fileManager.edit"));
        this.saveMenuItem.setText(this.translationsModel.translate("fileManager.save"));
        this.resetMenuItem.setText(this.translationsModel.translate("fileManager.reset"));
        this.deleteMenuItem.setText(this.translationsModel.translate("fileManager.delete"));
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        this.selectFileCommand = (SelectFileCommand) commands.get("selectFileCommand");
        this.fileManagerView.getSelectionModel().selectedItemProperty().removeListener(this.selectionListener);
        this.fileManagerView.getSelectionModel().selectedItemProperty().addListener(this.selectionListener);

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

        this.saveMenuItem.setOnAction(event -> commands.get("saveFileCommand").execute());
        this.resetMenuItem.setOnAction(event -> commands.get("resetFileCommand").execute());

        this.deleteMenuItem.setOnAction(event -> commands.get("showDeleteFileCommand").execute());

        this.fileManagerView.setCellFactory(listView -> {
            ListCell<String> cell = new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setText(null);
                    } else {
                        boolean unsaved = item.equals(fileModel.getEditedFile().orElse(null)) && fileModel.hasUnsavedEdits();
                        setText(unsaved ? item + " *" : item);
                    }
                }
            };

            cell.setOnContextMenuRequested(e -> {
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
    }

    @Override
    public Node getNode() {
        return this.fileManagerView;
    }

    public void onFileListChanged(FileListChangeEvent e) {
        this.updating = true;
        try {
            this.fileManagerView.getItems().setAll(this.fileModel.getCurrentBranchFiles());
        } finally {
            this.updating = false;
        }
        this.showSelectedFile();
        this.updateActions();
    }


    public void onFileSelectedChanged(FileSelectedChangeEvent e) {
        this.showSelectedFile();
        this.updateActions();
    }

    public void onFileEditStateChanged(FileEditStateChangeEvent e) {
        this.fileManagerView.refresh();
        this.updateActions();
    }

    private void showSelectedFile() {
        this.updating = true;
        try {
            fileModel.getSelectedFile().ifPresentOrElse(
                    this.fileManagerView.getSelectionModel()::select,
                    this.fileManagerView.getSelectionModel()::clearSelection
            );
        } finally {
            this.updating = false;
        }
    }

    private void updateActions() {
        boolean noFileSelected = fileModel.getSelectedFile().isEmpty();
        boolean editMode = fileModel.getEditedFile().isPresent();

        this.editMenuItem.setDisable(noFileSelected || editMode);
        this.saveMenuItem.setDisable(!editMode);
        this.resetMenuItem.setDisable(!editMode);
        this.deleteMenuItem.setDisable(noFileSelected);
    }

}
