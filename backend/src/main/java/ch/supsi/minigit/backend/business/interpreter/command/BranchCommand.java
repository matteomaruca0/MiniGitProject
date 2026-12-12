package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import com.google.inject.Inject;

import java.util.ArrayList;
import java.util.List;

public class BranchCommand extends RepositoryCommand {

    private final BranchBusinessInterface branchService;
    private final TranslationsBusinessInterface translationModel;

    @Inject
    protected BranchCommand(BranchBusinessInterface branchService, TranslationsBusinessInterface translationModel) {
        super("branch");
        this.branchService = branchService;
        this.translationModel = translationModel;
    }

    @Override
    public List<String> execute(ParsedCommand command) {

        if (command.synopsis() == CommandSynopsis.BRANCH_LIST) {
            return this.branchService.listBranches();
        }

        if (command.synopsis() == CommandSynopsis.BRANCH_STATUS) {
            List<String> list = new ArrayList<>();
            this.branchService.addedFiles().forEach(file -> list.add(this.translationModel.translate("branch.status.added", file)));
            this.branchService.modifiedFiles().forEach(file -> list.add(this.translationModel.translate("branch.status.modified", file)));
            this.branchService.deletedFiles().forEach(file -> list.add(this.translationModel.translate("branch.status.deleted", file)));
            // like git status: without changes the user gets a message, never an empty output (a blank line)
            if (list.isEmpty()) {
                return List.of(this.translationModel.translate("branch.status.clean"));
            }
            return list;
        }

        if (command.synopsis() == CommandSynopsis.BRANCH_DELETE) {
            String branchName = command.arguments().stream().findFirst().orElse(null);
            return List.of(this.translationModel.translate(this.branchService.deleteBranch(branchName), branchName));
        }

        throw new UnsupportedOperationException("The command " + command.synopsis() + " is not implemented yet");
    }
}
