package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import com.google.inject.Inject;

import java.util.ArrayList;
import java.util.List;

public class BranchCommand extends RepositoryCommand {

    private final BranchBusinessInterface branchService;

    @Inject
    protected BranchCommand(BranchBusinessInterface branchService) {
        super("branch");
        this.branchService = branchService;
    }

    @Override
    public List<String> execute(ParsedCommand command) {

        if (command.synopsis() == CommandSynopsis.BRANCH_LIST) {
            return this.branchService.listBranches();
        }

        if (command.synopsis() == CommandSynopsis.BRANCH_STATUS) {
            List<String> list = new ArrayList<>();
            this.branchService.addedFiles().forEach(file -> list.add("Added " + file));
            this.branchService.modifiedFiles().forEach(file -> list.add("Modified " + file));
            this.branchService.deletedFiles().forEach(file -> list.add("Deleted " + file));
            return list;
        }

        throw new UnsupportedOperationException("The command " + command.synopsis() + " is not implemented yet");
    }
}
