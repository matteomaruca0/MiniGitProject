package ch.supsi.minigit.frontend.view.CLI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.AboutEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.util.HashMap;
import java.util.List;

public class AboutViewCli implements DialogView {

    private static final String DEVELOPERS_KEY = "about.developers";

    private static final String CLIENT_VERSION_KEY = "about.clientVersion";

    private static final String BACKEND_VERSION_KEY = "about.backendVersion";

    private static final String VERSION_KEY = "about.versionWithBuildDate";

    private final CliConsoleInterface console;

    private AboutEventHandler aboutModel;

    private TranslationsEventHandler translationsModel;

    private List<String> about = List.of();

    @Inject
    protected AboutViewCli(CliConsoleInterface console) {
        this.console = console;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.aboutModel = model;
        this.translationsModel = model;
    }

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
