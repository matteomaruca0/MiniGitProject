package ch.supsi.minigit.frontend.view.CLI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.AboutEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import ch.supsi.minigit.frontend.view.DialogView;

import java.util.HashMap;
import java.util.List;

// the application info in the CLI, like the about dialog of the GUI: the name, then a label and its value per line
public class AboutViewCli implements DialogView {

    private static final String DEVELOPERS_KEY = "about.developers";

    private static final String CLIENT_VERSION_KEY = "about.clientVersion";

    private static final String BACKEND_VERSION_KEY = "about.backendVersion";

    // a version with its build date, e.g. 1.0 (built on 09-24-2026 at 13:43)
    private static final String VERSION_KEY = "about.versionWithBuildDate";

    private static AboutViewCli myself;

    private final CliConsoleInterface console;

    private AboutEventHandler aboutModel;

    private TranslationsEventHandler translationsModel;

    // the application info shown, read from the model when it is shown
    private List<String> about = List.of();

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
        this.aboutModel = model;
        this.translationsModel = model;
    }

    // e.g. Client version: 1.0 (built on 09-24-2026 at 13:43)
    private String line(String labelKey, String value) {
        return this.translationsModel.translate(labelKey) + ": " + value;
    }

    @Override
    public void show() {
        this.build();
        this.about.forEach(this.console::println);
    }

    @Override
    public void close() {
        // the application info stays on the terminal: there is nothing to close
    }

    private void build(){
        String clientVersion = this.translationsModel.translate(VERSION_KEY,
                this.aboutModel.getClientVersion(), this.aboutModel.getClientBuildDate());
        String backendVersion = this.translationsModel.translate(VERSION_KEY,
                this.aboutModel.getBackendVersion(), this.aboutModel.getBackendBuildDate());

        this.about = List.of(
                this.aboutModel.getApplicationName(),
                this.line(DEVELOPERS_KEY, String.join(", ", this.aboutModel.getDevelopers())),
                this.line(CLIENT_VERSION_KEY, clientVersion),
                this.line(BACKEND_VERSION_KEY, backendVersion));
    }

}
