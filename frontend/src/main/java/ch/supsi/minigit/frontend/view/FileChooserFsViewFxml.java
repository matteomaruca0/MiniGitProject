package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.OpenRepositoryCommand;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class FileChooserFsViewFxml implements FileChooserInterface{

    private static FileChooserFsViewFxml myself;

    private TranslationsEventHandler translationsModel;

    //Commands (necessary)
    private OpenRepositoryCommand openRepositoryCommand;

    private Window owner;

    public static FileChooserFsViewFxml getInstance(){
        if (myself == null)
            myself = new FileChooserFsViewFxml();

        return myself;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        createBehaviour(commands);
        this.translationsModel = model;
    }

    private void createBehaviour(HashMap<String, Command> commands){
        this.openRepositoryCommand = (OpenRepositoryCommand) commands.get("openRepositoryCommand");

        //No buttons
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
        FileChooser fc = new FileChooser();
        fc.setTitle(translationsModel.translate("fileChooser.choose"));
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON", "*.json"));
        File file = fc.showOpenDialog(this.owner);

        if (file!=null){
            this.openRepositoryCommand.setRepositoryInfo(file.toPath().toString());
            this.openRepositoryCommand.execute();
        }
    }

    @Override
    public void close() {
        //close by itself
    }

    @Override
    public void update() {
        //nothing
    }
}
