package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.event.FileEditStateChangeEvent;
import ch.supsi.minigit.frontend.event.FileSelectedChangeEvent;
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

    private TranslationsEventHandler translationsModel;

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
        this.translationsModel = model;
        this.fileModel = model;
        this.currentFileName.setText(this.translationsModel.translate("current.default.file"));
    }

    @Override
    public Node getNode() {
        return this.currentFileContainerPane;
    }

    public void onFileSelectedChange(FileSelectedChangeEvent event){
        this.showFileName();
    }

    public void onFileEditStateChange(FileEditStateChangeEvent event){
        this.showFileName();
    }

    private void showFileName(){
        this.currentFileName.setText(fileModel.getSelectedFile()
                .map(fileName -> fileName.equals(fileModel.getEditedFile().orElse(null)) && fileModel.hasUnsavedEdits()
                        ? fileName + " *" : fileName)
                .orElse(""));
    }

}
