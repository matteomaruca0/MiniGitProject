package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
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

    private FileEventHandler fileModel;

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
        this.fileModel = model;
        this.update();
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        // the content is only shown: the editor becomes editable with "Edit file"
        this.fileEditor.setEditable(false);
    }

    @Override
    public Node getNode() {
        return this.textEditorContainerPane;
    }

    @Override
    public void update() {
        // the last saved content of the selected file (user story 18), nothing if no file is selected
        this.fileEditor.setText(this.fileModel.getSelectedFileContent().orElse(""));
    }

}
