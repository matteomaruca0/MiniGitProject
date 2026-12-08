package ch.supsi.minigit.frontend.view.CLI;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.console.CliConsoleInterface;
import ch.supsi.minigit.frontend.model.CommandEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.util.HashMap;
import java.util.List;

// the help in the CLI, like the help dialog of the GUI: every command with its description, one per line
public class HelpViewCli implements DialogView {

    private final CliConsoleInterface console;

    private CommandEventHandler commandModel;

    // the help shown, read from the model when it is shown
    private List<String> help = List.of();

    // the single console of the CLI (see CliDiModule): the tests use their own console
    @Inject
    protected HelpViewCli(CliConsoleInterface console) {
        this.console = console;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, MiniGitEventHandler model) {
        this.commandModel = model;
    }

    @Override
    public void show() {
        this.build();
        this.help.forEach(this.console::println);
    }

    @Override
    public void close() {
        // the help stays on the terminal: there is nothing to close
    }

    private void build(){
        this.help = this.commandModel.getHelp();
    }

}
