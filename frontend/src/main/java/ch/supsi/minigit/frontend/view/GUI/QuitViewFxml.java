package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.event.QuitEvent;
import ch.supsi.minigit.frontend.model.ApplicationEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

import java.util.HashMap;

// quitting in the GUI, from the quit command, the quit menu or the close button of the window:
// with unsaved changes a dialog asks to quit without saving; when the application quits, its window is closed
public class QuitViewFxml implements DialogFxView {

    private static final String TITLE_KEY = "action.quit";

    private static final String QUESTION_KEY = "quit.question";

    private static QuitViewFxml myself;

    private ApplicationEventHandler applicationModel;

    private TranslationsEventHandler translationsModel;

    private Command confirmQuitCommand;

    // the main window: the dialog is shown over it, and it is closed when the application quits
    private Window owner;

    // created when the dialog is shown for the first time
    private Alert alert;

    private ButtonType yesButtonType;

    private QuitViewFxml() {}

    public static QuitViewFxml getInstance() {
        if (myself == null) {
            myself = new QuitViewFxml();
        }

        return myself;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.confirmQuitCommand = commands.get("confirmQuitCommand");
        this.applicationModel = model;
        this.translationsModel = model;
    }

    @Override
    public void initOwner(Window owner) {
        this.owner = owner;
    }

    private Alert createAlert() {
        this.yesButtonType = new ButtonType(this.translationsModel.translate("dialog.yes"), ButtonBar.ButtonData.YES);
        ButtonType noButtonType = new ButtonType(this.translationsModel.translate("dialog.no"), ButtonBar.ButtonData.NO);

        Alert quitAlert = new Alert(Alert.AlertType.CONFIRMATION, this.translationsModel.translate(QUESTION_KEY),
                this.yesButtonType, noButtonType);
        quitAlert.initOwner(this.owner);
        quitAlert.setTitle(this.translationsModel.translate(TITLE_KEY));
        quitAlert.setHeaderText(null);

        // Enter keeps the unsaved changes: losing them must be chosen explicitly
        ((Button) quitAlert.getDialogPane().lookupButton(this.yesButtonType)).setDefaultButton(false);
        ((Button) quitAlert.getDialogPane().lookupButton(noButtonType)).setDefaultButton(true);

        // No, Esc and the close button of the dialog go back to the application
        quitAlert.setOnHidden(event -> {
            if (this.yesButtonType.equals(quitAlert.getResult())) {
                this.confirmQuitCommand.execute();
            }
        });

        return quitAlert;
    }

    @Override
    public void show() {
        if (this.alert == null) {
            this.alert = this.createAlert();
        }

        // the answer is read when the dialog is hidden: it does not block the thread of JavaFX while it waits for it,
        // but it is modal over the main window, like the other dialogs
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

    public void onQuit(QuitEvent event) {
        // the application quits by closing its window, which is not closed by the close request of the user
        if (this.owner != null) {
            this.owner.hide();
        }
    }

}
