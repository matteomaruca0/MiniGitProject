package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.function.Consumer;

public class CommitMessageViewFxml implements CommitMessageView {

    private static CommitMessageViewFxml myself;

    private TranslationsEventHandler translationsModel;
    private Window owner;
    private Stage stage;
    private Consumer<String> onCommit;

    @FXML
    private VBox commitMessageContainerPane;
    @FXML
    private TextArea commitMessageTextArea;
    @FXML
    private Button cancelButton;
    @FXML
    private Button commitButton;

    private CommitMessageViewFxml() {}

    public static CommitMessageViewFxml getInstance() {
        if (myself == null) {
            myself = new CommitMessageViewFxml();
            try {
                URL fxmlUrl = CommitMessageViewFxml.class.getResource("/commitmessageview.fxml");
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
        this.translationsModel = model;
        this.cancelButton.setOnAction(event -> this.close());
        this.commitButton.setOnAction(event -> {
            Consumer<String> commit = this.onCommit;
            this.close();
            if (commit != null) {
                commit.accept(this.commitMessageTextArea.getText());
            }
        });
    }

    private Stage createStage() {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(this.owner);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle(this.translationsModel.translate("commit.message.title"));
        dialogStage.setResizable(false);
        dialogStage.setScene(new Scene(this.commitMessageContainerPane));
        return dialogStage;
    }

    @Override
    public void initOwner(Window owner) {
        this.owner = owner;
    }

    @Override
    public void show(Consumer<String> onCommit) {
        if (this.stage == null) {
            this.stage = this.createStage();
        }
        this.onCommit = onCommit;
        this.commitMessageTextArea.clear();
        this.stage.show();
        this.stage.toFront();
        this.commitMessageTextArea.requestFocus();
    }

    @Override
    public void show() {
        this.show(null);
    }

    @Override
    public void close() {
        if (this.stage != null) {
            this.stage.close();
        }
        this.onCommit = null;
    }

    @Override
    public Node getNode() {
        return this.commitMessageContainerPane;
    }

    @Override
    public void update() {
    }
}
