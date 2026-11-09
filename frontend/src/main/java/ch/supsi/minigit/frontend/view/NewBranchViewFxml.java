package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.CheckoutNewBranchCommand;
import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.NewFileCommand;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class NewBranchViewFxml implements DialogFxView{

    private static final String TITLE_KEY = "action.newBranch";

    private static NewBranchViewFxml myself;

    private TranslationsEventHandler translationsModel;

    private Window owner;

    // created when the dialog is shown for the first time
    private Stage stage;

    @FXML
    private VBox newBranchContainerPane;

    @FXML
    private Label branchNameLabel;

    @FXML
    private TextField branchNameTextField;

    @FXML
    private Button cancelButton;

    @FXML
    private Button createButton;

    private NewBranchViewFxml() {}

    public static NewBranchViewFxml getInstance() {
        if (myself == null) {
            myself = new NewBranchViewFxml();

            try {
                URL fxmlUrl = NewFileViewFxml.class.getResource("/newbranchview.fxml");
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
        this.translationsModel = model;
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        CheckoutNewBranchCommand checkoutNewBranchCommand = (CheckoutNewBranchCommand) commands.get("checkoutNewBranchCommand");

        this.createButton.setOnAction(event -> {
            checkoutNewBranchCommand.setBranchName(this.branchNameTextField.getText());
            checkoutNewBranchCommand.execute();
        });

        this.cancelButton.setOnAction(event -> this.close());
    }


    @Override
    public void initOwner(Window owner) {
        this.owner = owner;
    }

    @Override
    public Node getNode() {
        return this.newBranchContainerPane;
    }

    @Override
    public void show() {
        if (this.stage == null) {
            this.stage = this.createStage();
        }

        this.branchNameTextField.clear();

        this.stage.show();
        this.stage.toFront();
        this.branchNameTextField.requestFocus();
    }

    private Stage createStage() {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(this.owner);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle(this.translationsModel.translate(TITLE_KEY));
        dialogStage.setResizable(false);
        dialogStage.setScene(new Scene(this.newBranchContainerPane));
        return dialogStage;
    }

    @Override
    public void close() {
        if (this.stage != null) {
            this.stage.close();
        }
    }

    @Override
    public void update() {
        //Nothing
    }
}
