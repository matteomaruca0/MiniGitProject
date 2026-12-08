package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

import java.util.HashMap;

public class UnsavedFileViewFxml implements DialogFxView {

    private static final String TITLE_KEY = "action.editFile";

    private static final String QUESTION_KEY = "file.unsaved.question";

    private FileEventHandler fileModel;

    private TranslationsEventHandler translationsModel;

    private Command saveFileEditsCommand;

    private Command discardFileEditsCommand;

    private Window owner;

    private Alert alert;

    private ButtonType saveButtonType;

    private ButtonType discardButtonType;

    protected UnsavedFileViewFxml() {}

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.saveFileEditsCommand = commands.get("saveFileEditsCommand");
        this.discardFileEditsCommand = commands.get("discardFileEditsCommand");
        this.fileModel = model;
        this.translationsModel = model;
        this.alert = null;
    }

    @Override
    public void initOwner(Window owner) {
        this.owner = owner;
    }

    private Alert createAlert() {
        this.saveButtonType = new ButtonType(this.translationsModel.translate("file.unsaved.save"), ButtonBar.ButtonData.YES);
        this.discardButtonType = new ButtonType(this.translationsModel.translate("file.unsaved.discard"), ButtonBar.ButtonData.NO);
        ButtonType cancelButtonType = new ButtonType(this.translationsModel.translate("file.unsaved.cancel"), ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert unsavedAlert = new Alert(Alert.AlertType.CONFIRMATION, "",
                this.saveButtonType, this.discardButtonType, cancelButtonType);
        unsavedAlert.initOwner(this.owner);
        unsavedAlert.setTitle(this.translationsModel.translate(TITLE_KEY));
        unsavedAlert.setHeaderText(null);

        unsavedAlert.setOnHidden(event -> {
            if (this.saveButtonType.equals(unsavedAlert.getResult())) {
                this.saveFileEditsCommand.execute();
            } else if (this.discardButtonType.equals(unsavedAlert.getResult())) {
                this.discardFileEditsCommand.execute();
            }
        });

        return unsavedAlert;
    }

    @Override
    public void show() {
        if (this.alert == null) {
            this.alert = this.createAlert();
        }

        this.alert.setContentText(this.translationsModel.translate(QUESTION_KEY, this.fileModel.getEditedFile().orElse("")));
        this.alert.setResult(null);
        this.alert.show();
    }

    @Override
    public void close() {
        if (this.alert != null) {
            this.alert.close();
        }
    }

    @Override
    public Node getNode() {
        return this.alert == null ? null : this.alert.getDialogPane();
    }

}
