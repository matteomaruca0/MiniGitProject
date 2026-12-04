package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.HelpBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import com.google.inject.Inject;

import java.util.List;

// h: asks the client to show the help (HelpModel)
public class HelpCommand implements InterpreterCommand {

    private final HelpBusinessInterface helpmodel;

    @Inject
    protected HelpCommand(HelpBusinessInterface helpmodel) {
        this.helpmodel = helpmodel;
    }

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public boolean requiresRepository() {
        return false;
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return helpmodel.getHelp();
    }
}
