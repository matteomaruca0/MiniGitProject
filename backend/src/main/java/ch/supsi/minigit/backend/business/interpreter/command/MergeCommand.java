package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.UncommittedChangesException;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import ch.supsi.minigit.backend.business.model.TranslationsModel;
import ch.supsi.minigit.backend.business.service.BranchService;

import java.util.List;

public class MergeCommand extends RepositoryCommand{

    private final BranchBusinessInterface branchService;
    private final TranslationsBusinessInterface translationModel;

    public MergeCommand(){
        this(BranchService.getInstance(), TranslationsModel.getInstance());
    }

    protected MergeCommand(BranchBusinessInterface branchService, TranslationsBusinessInterface translationModel) {
        super("merge");
        this.branchService = branchService;
        this.translationModel = translationModel;
    }

    @Override
    public List<String> execute(ParsedCommand command) {

        String branchName = command.arguments().stream().findFirst().orElse(null);

        if (branchName != null) {
            if (command.synopsis() == CommandSynopsis.MERGE) {
                try {
                    return List.of(translationModel.translate(this.branchService.mergeBranch(branchName)) + " " + branchName);
                } catch (NoRepositoryOpenException | UncommittedChangesException | BranchNotFoundException e) {
                    return List.of(this.translationModel.translate(e));
                }
            }
        }

        return List.of(translationModel.translate("branch.merge.invalid"));
    }
}
