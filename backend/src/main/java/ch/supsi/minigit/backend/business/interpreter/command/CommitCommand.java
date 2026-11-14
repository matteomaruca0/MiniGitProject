package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.NothingToCommitException;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import ch.supsi.minigit.backend.business.model.TranslationsModel;
import ch.supsi.minigit.backend.business.service.BranchService;

import java.util.List;

public class CommitCommand extends RepositoryCommand {

    private final BranchBusinessInterface branchService;
    private final TranslationsBusinessInterface translationsModel;

    public CommitCommand() {
        this(BranchService.getInstance(), TranslationsModel.getInstance());
    }

    protected CommitCommand(BranchBusinessInterface branchService, TranslationsBusinessInterface translations) {
        super("commit");
        this.branchService = branchService;
        this.translationsModel = translations;
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        try {
            this.branchService.commit(command.flags().get("-m"), command.arguments());
            return List.of(this.translationsModel.translate("commit.success"));
        } catch (NoRepositoryOpenException | FileNotFoundException | NothingToCommitException e) {
            return List.of(this.translationsModel.translate(e));
        }
    }
}
