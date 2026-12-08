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

public class QuitViewFxml implements DialogFxView {

    private static final String TITLE_KEY = "action.quit";

    private static final String QUESTION_KEY = "quit.question";

    private ApplicationEventHandler applicationModel;

    private TranslationsEventHandler translationsModel;

    private Command confirmQuitCommand;

    private Window owner;

    private Alert alert;

    private ButtonType yesButtonType;

    protected QuitViewFxml() {}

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

        ((Button) quitAlert.getDialogPane().lookupButton(this.yesButtonType)).setDefaultButton(false);
        ((Button) quitAlert.getDialogPane().lookupButton(noButtonType)).setDefaultButton(true);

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
        if (this.owner != null) {
            this.owner.hide();
        }
    }

}
