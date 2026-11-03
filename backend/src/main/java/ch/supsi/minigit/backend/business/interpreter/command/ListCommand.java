package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

public class ListCommand implements InterpreterCommand {
    @Override
    public String getName() {
        return "ls";
    }

    @Override
    public boolean requiresRepository() {
        return true;
    }

    @Override
    public CommandResult execute(ParsedCommand command, Client client) {
        //FIXME: implement touch command (we already have commands in fileservice to list files, we just need the forntend info)
        return CommandResult.listFile();
    }
}
