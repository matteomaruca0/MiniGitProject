package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import ch.supsi.minigit.backend.business.model.TranslationsModel;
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

    //TODO mettere aposto io toglierei i CommandResult (vediamo se mettere tutto l'interpreter nel frontend)
    @Override
    public CommandResult execute(ParsedCommand command, Client client) {
        if (command.synopsis() == CommandSynopsis.BRANCH_LIST) {
            //try e catch
            return CommandResult.of(this.branchService.listBranches());
        }

        if (command.synopsis() == CommandSynopsis.BRANCH_STATUS) {
//            try {
                BranchStatusDTO status = this.branchService.branchStatus();
//            } catch (NoRepositoryOpenException e){
//                return CommandResult.of(this.translationModel.translate(e));
//            }
            List<String> output = new ArrayList<>();
            status.addedFiles().forEach(file -> output.add("Added " + file));
            status.modifiedFiles().forEach(file -> output.add("Modified " + file));
            status.deletedFiles().forEach(file -> output.add("Deleted " + file));
            return CommandResult.of(output);
        }

        throw new UnsupportedOperationException("The command " + command.synopsis() + " is not implemented yet");
    }
}

