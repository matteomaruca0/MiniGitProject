package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.ChangeFileContentCommand;
import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.event.FileContentChangeEvent;
import ch.supsi.minigit.frontend.event.snapshot.FileContentState;
import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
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

    private static TextEditorViewFxml myself;

    //private FileEventHandler fileModel;

    private ChangeFileContentCommand changeFileContentCommand;

    // true while update() shows the content of the model: this change is not typed by the user
    private boolean updating;

    // the content typed in the file in edit mode is kept in the model, pending until it is saved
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

    private TextEditorViewFxml() {}

    public static TextEditorViewFxml getInstance() {
        if (myself == null) {
            myself = new TextEditorViewFxml();

            try {
                URL fxmlUrl = TextEditorViewFxml.class.getResource("/texteditorview.fxml");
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
        this.createBehaviour(commands);
        //this.fileModel = model;
        this.update();
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        // the content is only shown: the editor becomes editable with "Edit file"
        this.fileEditor.setEditable(false);

        // the view is a singleton, initialized again by every application (e.g. in the tests): the listener is added once
        this.changeFileContentCommand = (ChangeFileContentCommand) commands.get("changeFileContentCommand");
        this.fileEditor.textProperty().removeListener(this.contentListener);
        this.fileEditor.textProperty().addListener(this.contentListener);
    }

    @Override
    public Node getNode() {
        return this.textEditorContainerPane;
    }

    @Override
    public void update() {
        // in edit mode the pending content, otherwise the last saved content of the selected file (user story 18),
        // nothing if no file is selected; the typed content is not set again, so the caret stays where it is
//        this.updating = true;
//        try {
//            String content = this.fileModel.getEditedContent()
//                    .or(this.fileModel::getSelectedFileContent)
//                    .orElse("");
//            if (!content.equals(this.fileEditor.getText())) {
//                this.fileEditor.setText(content);
//            }
//        } finally {
//            this.updating = false;
//        }
//
//        // only the file in edit mode can be changed, its name cannot (user story 10)
//        this.fileEditor.setEditable(this.fileModel.getEditedFile().isPresent());
    }

    public void onFileContentChange(FileContentChangeEvent event){
        FileContentState state = event.getFileContentState();

        this.updating = true;
        try {
            if (!state.content().equals(this.fileEditor.getText()))
                this.fileEditor.setText(state.content());
        } finally {
            this.updating = false;
        }

        // only the file in edit mode can be changed, its name cannot (user story 10)
        this.fileEditor.setEditable(state.editable());
    }

}
