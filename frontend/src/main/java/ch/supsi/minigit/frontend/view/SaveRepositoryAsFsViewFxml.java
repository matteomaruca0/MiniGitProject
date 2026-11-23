package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.OpenRepositoryCommand;
import ch.supsi.minigit.frontend.command.SaveRepositoryAsCommand;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.scene.Node;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.util.HashMap;

public class SaveRepositoryAsFsViewFxml implements SaveRepositoryAsInterface {
    private static final String INSERT_NEW_REPO_KEY = "action.newRepository";

    private static SaveRepositoryAsFsViewFxml myself;

    private TranslationsEventHandler translationModel;

    //Commands
    SaveRepositoryAsCommand saveRepositoryAsCommand;

    private Window owner;

    public static SaveRepositoryAsFsViewFxml getInstance(){
        if (myself == null)
            myself = new SaveRepositoryAsFsViewFxml();

        return myself;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        createBehaviour(commands);
        this.translationModel = model;
    }

    private void createBehaviour(HashMap<String, Command> commands){
        this.saveRepositoryAsCommand = (SaveRepositoryAsCommand) commands.get("saveRepositoryAsCommand");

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
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(this.translationModel.translate(INSERT_NEW_REPO_KEY));
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.setInitialFileName("repository.json");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON Files (*.json)", "*.json")
        );

        File selectedFile = fileChooser.showSaveDialog(this.owner);

        if (selectedFile != null) {
            String destination = selectedFile.getAbsolutePath();

            this.saveRepositoryAsCommand.setRepositoryName(destination);
            // the file chooser has already asked the user to replace an existing file
            this.saveRepositoryAsCommand.setOverwrite(true);
            this.saveRepositoryAsCommand.execute();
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
