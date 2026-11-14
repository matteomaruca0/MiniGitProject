package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import ch.supsi.minigit.backend.business.service.BranchService;

import java.util.ArrayList;
import java.util.List;

public class BranchCommand extends RepositoryCommand {

    private final BranchBusinessInterface branchService;

    public BranchCommand() {
        this(BranchService.getInstance());
    }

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
            BranchStatusDTO status = this.branchService.branchStatus();

            if (status != null) {
                List<String> list = new ArrayList<>();
                status.addedFiles().forEach(file -> list.add("Added " + file));
                status.modifiedFiles().forEach(file -> list.add("Modified " + file));
                status.deletedFiles().forEach(file -> list.add("Deleted " + file));
                return list;
            }
        }

        throw new UnsupportedOperationException("The command " + command.synopsis() + " is not implemented yet");
    }
}
