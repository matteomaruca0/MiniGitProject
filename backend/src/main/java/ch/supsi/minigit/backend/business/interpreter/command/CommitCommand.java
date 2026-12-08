package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import com.google.inject.Inject;

import java.util.List;

public class CommitCommand extends RepositoryCommand {

    private final BranchBusinessInterface branchService;
    private final TranslationsBusinessInterface translationsModel;

    @Inject
    protected CommitCommand(BranchBusinessInterface branchService, TranslationsBusinessInterface translations) {
        super("commit");
        this.branchService = branchService;
        this.translationsModel = translations;
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        this.branchService.commit(command.flags().get("-m"), command.arguments());
        return List.of(this.translationsModel.translate("commit.success"));
    }
}
