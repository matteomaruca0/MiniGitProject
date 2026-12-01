package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.net.URL;

public class CurrentFileViewFxml implements UncontrolledFxView {

    private FileEventHandler fileModel;

    @FXML
    private HBox currentFileContainerPane;

    @FXML
    private Label currentFileLabel;

    @FXML
    private Label currentFileName;

    // the FXML is loaded with the translations of the language in the preferences, so that it can use %key texts
    @Inject
    protected CurrentFileViewFxml(TranslationsEventHandler translations) {
        try {
            URL fxmlUrl = CurrentFileViewFxml.class.getResource("/currentfileview.fxml");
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
