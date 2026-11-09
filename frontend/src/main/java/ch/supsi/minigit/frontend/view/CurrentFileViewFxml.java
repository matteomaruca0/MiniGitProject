package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.net.URL;

public class CurrentFileViewFxml implements UncontrolledFxView {

    private static CurrentFileViewFxml myself;

    private FileEventHandler fileModel;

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
        this.fileModel = model;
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
        this.currentFileName.setText(this.fileModel.getSelectedFile()
                .map(fileName -> fileName.equals(this.fileModel.getEditedFile().orElse(null)) && this.fileModel.hasUnsavedEdits()
                        ? fileName + " *" : fileName)
                .orElse(""));
    }

}
