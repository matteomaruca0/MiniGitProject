package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.PreferencesEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class FileChooserViewFxml implements DialogFxView{

    private static FileChooserViewFxml myself;

    private TranslationsEventHandler translationsModel;

    private Window owner;

    private Stage stage;

    @FXML
    private VBox filechooserContainerPane;

    @FXML
    private Label chooseLabel;

    @FXML
    private Button chooseButton;


    public static FileChooserViewFxml getInstance(){
        if (myself == null) {
            myself = new FileChooserViewFxml();

            try {
                URL fxmlUrl = PreferencesViewFxml.class.getResource("/filechooserview.fxml");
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
    public void initOwner(Window owner) {
        this.owner = owner;
    }

    @Override
    public Node getNode() {
        return null;
    }

    @Override
    public void show() {

    }

    @Override
    public void close() {

    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {

    }

    @Override
    public void update() {

    }
}
