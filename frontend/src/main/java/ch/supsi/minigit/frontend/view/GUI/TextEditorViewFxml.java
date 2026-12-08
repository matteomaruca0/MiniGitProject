package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.ChangeFileContentCommand;
import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.event.FileContentChangeEvent;
import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import com.google.inject.Inject;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class TextEditorViewFxml implements ControlledFxView {

    private FileEventHandler fileModel;

    private ChangeFileContentCommand changeFileContentCommand;

    private boolean updating;

    private final ChangeListener<String> contentListener = (observable, previous, content) -> {
        if (!this.updating && this.fileEditor.isEditable()) {
            this.changeFileContentCommand.setContent(content);
            this.changeFileContentCommand.execute();
        }
    };

    @FXML
    private ScrollPane textEditorContainerPane;

    @FXML
    private TextArea fileEditor;

    @Inject
    protected TextEditorViewFxml(TranslationsEventHandler translations) {
        try {
            URL fxmlUrl = TextEditorViewFxml.class.getResource("/texteditorview.fxml");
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
        this.fileModel = model;
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        this.fileEditor.setEditable(false);

        this.changeFileContentCommand = (ChangeFileContentCommand) commands.get("changeFileContentCommand");
        this.fileEditor.textProperty().removeListener(this.contentListener);
        this.fileEditor.textProperty().addListener(this.contentListener);
    }

    @Override
    public Node getNode() {
        return this.textEditorContainerPane;
    }

    public void onFileContentChange(FileContentChangeEvent event){
        String content = this.fileModel.getEditedContent()
                .or(this.fileModel::getSelectedFileContent)
                .orElse("");

        this.updating = true;
        try {
            if (!content.equals(this.fileEditor.getText())) {
                this.fileEditor.setText(content);
            }
        } finally {
            this.updating = false;
        }

        this.fileEditor.setEditable(this.fileModel.getEditedFile().isPresent());
    }

}
