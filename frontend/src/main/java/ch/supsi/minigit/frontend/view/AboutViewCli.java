package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;

import java.util.HashMap;

// the application info in the CLI, like the about dialog of the GUI
public class AboutViewCli implements DialogView {

    private static AboutViewCli myself;

    private final CliConsoleInterface console;

    private TranslationsEventHandler translationsModel;

    // allows tests to use their own console
    protected AboutViewCli(CliConsoleInterface console) {
        this.console = console;
    }

    public static AboutViewCli getInstance() {
        if (myself == null) {
            myself = new AboutViewCli(CliConsole.getInstance());
        }

        return myself;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.translationsModel = model;
    }

    @Override
    public void update() {
        // TODO: get the application info (name, developers, release number and build date) from the model
    }

    @Override
    public void show() {
        this.console.println(this.translationsModel.translate("about.placeholder"));
    }

    @Override
    public void close() {
        // the application info stays on the terminal: there is nothing to close
    }

}
