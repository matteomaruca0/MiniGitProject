package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteUserCommandCommand;
import ch.supsi.minigit.frontend.event.RepositoryChangeEvent;
import ch.supsi.minigit.frontend.event.snapshot.RepositoryInfoState;
import ch.supsi.minigit.frontend.model.CommandEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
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

    private static CommandLineViewFxml myself;

    private CommandEventHandler commandModel;

    private RepositoryEventHandler repositoryModel;

    private Command showPreferencesCommand;

    private Command showHelpCommand;

    private Command showAboutCommand;

    private Command quitCommand;

    @FXML
    private HBox commandLineContainerPane;

    @FXML
    private Label commandLabel;

    @FXML
    private TextField commandTextField;

    @FXML
    private Button enterButton;

    private CommandLineViewFxml() {}

    public static CommandLineViewFxml getInstance() {
        if (myself == null) {
            myself = new CommandLineViewFxml();

            try {
                URL fxmlUrl = CommandLineViewFxml.class.getResource("/commandlinebar.fxml");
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

        // useful in case we need to fetch extra info from our filesystem model
        this.commandModel = model;
        this.repositoryModel = model;
        // the view is a singleton, initialized again by every application (e.g. in the tests): it starts from the model
        this.update();
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        ExecuteUserCommandCommand command = (ExecuteUserCommandCommand) commands.get("executeUserCommandCommand");
        this.showPreferencesCommand = commands.get("showPreferencesCommand");
        this.showHelpCommand = commands.get("showHelpCommand");
        this.showAboutCommand = commands.get("showAboutCommand");
        this.quitCommand = commands.get("quitCommand");

        this.enterButton.setOnAction(event -> this.execute(command));
        this.commandTextField.setOnAction(event -> this.execute(command));
    }

    private void execute(ExecuteUserCommandCommand command) {
        command.setUserCommand(this.commandTextField.getText());
        command.execute();
        this.commandTextField.clear(); // faq 18

        // preferences, help and about open their dialog, like the menu
        if (this.commandModel.hasRequestedPreferences()) {
            this.showPreferencesCommand.execute();
        }
        if (this.commandModel.hasRequestedHelp()) {
            this.showHelpCommand.execute();
        }
        if (this.commandModel.hasRequestedAbout()) {
            this.showAboutCommand.execute();
        }
        // quit does the same as the quit menu and the close button of the window
        if (this.commandModel.hasRequestedQuit()) {
            this.quitCommand.execute();
        }
    }

    @Override
    public Node getNode() {
        return this.commandLineContainerPane;
    }

    @Override
    public void update() {
        // the commands work on the open repository: the command line is disabled until one is created or opened (Q&A 7)
//        boolean openRepo = this.repositoryModel.isOpenRepo();
//        this.commandTextField.setDisable(!openRepo);
//        this.enterButton.setDisable(!openRepo);
    }

    public void onRepositoryChangeEvent(RepositoryChangeEvent event){
        /*RepositoryInfoState infoState =*/
    }

}
