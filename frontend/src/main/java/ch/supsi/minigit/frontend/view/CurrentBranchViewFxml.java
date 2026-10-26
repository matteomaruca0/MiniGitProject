package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.net.URL;

public class CurrentBranchViewFxml implements UncontrolledFxView {

    private static CurrentBranchViewFxml myself;

    private RepositoryEventHandler repositoryModel;

    @FXML
    private HBox currentBranchContainerPane;

    @FXML
    private Label currentBranchLabel;

    @FXML
    private Label currentBranchName;

    private CurrentBranchViewFxml() {}

    public static CurrentBranchViewFxml getInstance() {
        if (myself == null) {
            myself = new CurrentBranchViewFxml();

            try {
                URL fxmlUrl = CurrentBranchViewFxml.class.getResource("/currentbranchview.fxml");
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
        this.currentBranchName.setText("current branch name");
        this.repositoryModel = (RepositoryEventHandler) model;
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
