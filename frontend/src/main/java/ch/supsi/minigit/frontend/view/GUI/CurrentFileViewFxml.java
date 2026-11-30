package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.event.FileContentChangeEvent;
import ch.supsi.minigit.frontend.event.FileEditStateChangedEvent;
import ch.supsi.minigit.frontend.event.FileSelectedChangedEvent;
import ch.supsi.minigit.frontend.event.snapshot.FileManagerState;
import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.net.URL;

public class CurrentFileViewFxml implements UncontrolledFxView {

    private static CurrentFileViewFxml myself;

    private TranslationsEventHandler translationsModel;

    @FXML
    private HBox currentFileContainerPane;

    @FXML
    private Label currentFileLabel;

    @FXML
    private Label currentFileName;

    private CurrentFileViewFxml() {}

    public static CurrentFileViewFxml getInstance() {
        if (myself == null) {
            myself = new CurrentFileViewFxml();

            try {
                URL fxmlUrl = CurrentFileViewFxml.class.getResource("/currentfileview.fxml");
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
    public void initialize(MiniGitEventHandler model) {
        this.translationsModel = model;
        this.currentFileName.setText(this.translationsModel.translate("current.default.file"));
        this.update();
    }

    @Override
    public Node getNode() {
        return this.currentFileContainerPane;
    }

    @Override
    public void update() {
        // the name of the file shown by the text editor, none if no file is selected,
        // with an asterisk if it has unsaved edits (user story 13)
//        this.currentFileName.setText(this.fileModel.getSelectedFile()
//                .map(fileName -> fileName.equals(this.fileModel.getEditedFile().orElse(null)) && this.fileModel.hasUnsavedEdits()
//                        ? fileName + " *" : fileName)
//                .orElse(""));
    }

    public void onFileSelectedChange(FileSelectedChangedEvent event){
        this.showFileName(event.getState());
    }

    public void onFileEditStateChange(FileEditStateChangedEvent event){
        this.showFileName(event.getState());
    }

    private void showFileName(FileManagerState fileManagerState){
        this.currentFileName.setText(fileManagerState.selectedFile()
                .map(fileName -> fileName.equals(fileManagerState.editedFile().orElse(null)) && fileManagerState.hasUnsavedEdits()
                        ? fileName + " *" : fileName)
                .orElse(""));
    }

}
