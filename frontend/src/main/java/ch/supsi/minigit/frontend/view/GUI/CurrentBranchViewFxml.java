package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.event.RepositoryChangeEvent;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.net.URL;

public class CurrentBranchViewFxml implements UncontrolledFxView {
    private TranslationsEventHandler translationModel;

    private RepositoryEventHandler repositoryModel;

    @FXML
    private HBox currentBranchContainerPane;

    @FXML
    private Label currentBranchLabel;

    @FXML
    private Label currentBranchName;

    // the FXML is loaded with the translations of the language in the preferences, so that it can use %key texts
    @Inject
    protected CurrentBranchViewFxml(TranslationsEventHandler translations) {
        try {
            URL fxmlUrl = CurrentBranchViewFxml.class.getResource("/currentbranchview.fxml");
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
        this.translationModel = model;
        this.repositoryModel = model;
        this.currentBranchName.setText(translationModel.translate("branch.current.default"));
    }

    @Override
    public Node getNode() {
        return this.currentBranchContainerPane;
    }

    public void onChangeBranch(RepositoryChangeEvent repositoryChangeEvent){
        if (repositoryModel.isOpenRepo())
            this.currentBranchName.setText(repositoryModel.getCurrentBranchName().orElse("None"));
        else
            this.currentBranchName.setText(this.translationModel.translate("branch.current.default"));
    }

}
