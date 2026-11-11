package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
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
    private final TranslationsBusinessInterface translationModel;

    public BranchCommand() {
        this(BranchService.getInstance(), TranslationsModel.getInstance());
    }

    protected BranchCommand(BranchBusinessInterface branchService, TranslationsBusinessInterface translationModel) {
        super("branch");
        this.branchService = branchService;
        this.translationModel = translationModel;
    }

    @Override
    public List<String> execute(ParsedCommand command) {

        if (command.synopsis() == CommandSynopsis.BRANCH_LIST) {
            try {
                return this.branchService.listBranches();
            }catch (NoRepositoryOpenException e){
                return List.of(translationModel.translate(e));
            }
        }

        if (command.synopsis() == CommandSynopsis.BRANCH_STATUS) {
            BranchStatusDTO status = null;

            try {
                status = this.branchService.branchStatus();
            } catch (NoRepositoryOpenException e){
                return List.of(this.translationModel.translate(e));
            }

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

