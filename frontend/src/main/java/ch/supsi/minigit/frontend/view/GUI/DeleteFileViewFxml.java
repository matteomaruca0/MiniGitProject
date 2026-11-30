package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

import java.util.HashMap;

// "Delete file" (user story 12): a dialog asks to confirm the delete of the selected file
public class DeleteFileViewFxml implements DialogFxView {

    private static final String TITLE_KEY = "action.deleteFile";

    private static final String QUESTION_KEY = "file.delete.question";

    private static DeleteFileViewFxml myself;

    private FileEventHandler fileModel;

    private TranslationsEventHandler translationsModel;

    private Command deleteFileCommand;

    // the main window: the dialog is shown over it
    private Window owner;

    // created when the dialog is shown for the first time
    private Alert alert;

    private ButtonType yesButtonType;

    private DeleteFileViewFxml() {}

    public static DeleteFileViewFxml getInstance() {
        if (myself == null) {
            myself = new DeleteFileViewFxml();
        }

        return myself;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.deleteFileCommand = commands.get("deleteFileCommand");
        this.fileModel = model;
        this.translationsModel = model;
        // the view is a singleton, initialized again by every application (e.g. in the tests): its dialog is created again
        this.alert = null;
    }

    @Override
    public void initOwner(Window owner) {
        this.owner = owner;
    }

    private Alert createAlert() {
        this.yesButtonType = new ButtonType(this.translationsModel.translate("dialog.yes"), ButtonBar.ButtonData.YES);
        ButtonType noButtonType = new ButtonType(this.translationsModel.translate("dialog.no"), ButtonBar.ButtonData.NO);

        Alert deleteAlert = new Alert(Alert.AlertType.CONFIRMATION, "", this.yesButtonType, noButtonType);
        deleteAlert.initOwner(this.owner);
        deleteAlert.setTitle(this.translationsModel.translate(TITLE_KEY));
        deleteAlert.setHeaderText(null);

        // Enter keeps the file: deleting it must be chosen explicitly
        ((Button) deleteAlert.getDialogPane().lookupButton(this.yesButtonType)).setDefaultButton(false);
        ((Button) deleteAlert.getDialogPane().lookupButton(noButtonType)).setDefaultButton(true);

        // No, Esc and the close button of the dialog keep the file
        deleteAlert.setOnHidden(event -> {
            if (this.yesButtonType.equals(deleteAlert.getResult())) {
                this.deleteFileCommand.execute();
            }
        });

        return deleteAlert;
    }

    @Override
    public void show() {
        if (this.alert == null) {
            this.alert = this.createAlert();
        }

        // the answer is read when the dialog is hidden, like the quit dialog
        this.alert.setContentText(this.translationsModel.translate(QUESTION_KEY, this.fileModel.getSelectedFile().orElse("")));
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

    @Override
    public void update() {
        // the question is built when the dialog is shown
    }

}
