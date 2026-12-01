package ch.supsi.minigit.frontend.view;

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
        this.currentBranchName.setText("current branch name");
        this.repositoryModel = model;
    }

    @Override
    public Node getNode() {
        return this.currentBranchContainerPane;
    }

    @Override
    public void update() {
        // get your data from the model, if needed, then update this view here

        if (repositoryModel.isOpenRepo())
            this.currentBranchName.setText(repositoryModel.getCurrentBranchName().orElse("None"));
        else
            this.currentBranchName.setText("current branch name");
    }

}
