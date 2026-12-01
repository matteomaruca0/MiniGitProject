package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteUserCommandCommand;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class CommandLineViewFxml implements ControlledFxView {

    private RepositoryEventHandler repositoryModel;

    @FXML
    private HBox commandLineContainerPane;

    @FXML
    private Label commandLabel;

    @FXML
    private TextField commandTextField;

    @FXML
    private Button enterButton;

    // the FXML is loaded with the translations of the language in the preferences, so that it can use %key texts
    @Inject
    protected CommandLineViewFxml(TranslationsEventHandler translations) {
        try {
            URL fxmlUrl = CommandLineViewFxml.class.getResource("/commandlinebar.fxml");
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

        this.repositoryModel = model;
        // the view starts from the state of the model
        this.update();
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        // only the filesystem and VCS commands (and clear): preferences, help, about and quit are in the menu bar
        ExecuteUserCommandCommand command = (ExecuteUserCommandCommand) commands.get("executeUserCommandCommand");

        this.enterButton.setOnAction(event -> this.execute(command));
        this.commandTextField.setOnAction(event -> this.execute(command));
    }

    private void execute(ExecuteUserCommandCommand command) {
        command.setUserCommand(this.commandTextField.getText());
        command.execute();
        this.commandTextField.clear(); // faq 18
    }

    @Override
    public Node getNode() {
        return this.commandLineContainerPane;
    }

    @Override
    public void update() {
        // the commands work on the open repository: the command line is disabled until one is created or opened (Q&A 7)
        boolean openRepo = this.repositoryModel.isOpenRepo();
        this.commandTextField.setDisable(!openRepo);
        this.enterButton.setDisable(!openRepo);
    }

}
