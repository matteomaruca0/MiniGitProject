package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.UncommittedChangesException;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import ch.supsi.minigit.backend.business.model.TranslationsModel;
import ch.supsi.minigit.backend.business.service.BranchService;

import java.util.List;

public class CheckoutCommand extends RepositoryCommand{

    private final BranchBusinessInterface branchService;
    private final TranslationsBusinessInterface translationModel;

    public CheckoutCommand() {
        this(BranchService.getInstance(), TranslationsModel.getInstance());
    }

    protected CheckoutCommand(BranchBusinessInterface branchService, TranslationsBusinessInterface translationModel){
        super("checkout");
        this.branchService = branchService;
        this.translationModel = translationModel;
    }

    @Override
    public CommandResult execute(ParsedCommand command, Client client) {
        //Il nome del branch in input fa parte del parsed command
        String branchName = command.arguments().stream().findFirst().orElse(null);

        if (branchName != null && !branchName.isBlank()) {
            if (command.synopsis() == CommandSynopsis.CHECKOUT){
                try {
                    return CommandResult.of(this.translationModel.translate(this.branchService.checkout(branchName)) + " " + branchName);
                } catch (NoRepositoryOpenException | BranchNotFoundException | UncommittedChangesException e) {
                    return CommandResult.of(this.translationModel.translate(e));
                }
            }

            if (command.synopsis() == CommandSynopsis.CHECKOUT_NEW_BRANCH){
                try {

                    return CommandResult.of(List.of(
                            this.translationModel.translate(this.branchService.newBranch(branchName)) + " " + branchName,
                            this.translationModel.translate(this.branchService.checkout(branchName)) + " " + branchName
                    ));
                } catch (NoRepositoryOpenException | BranchNotFoundException | UncommittedChangesException e) {
                    return CommandResult.of(this.translationModel.translate(e));
                }
            }

        }

        return CommandResult.of("branch.checkout.invalid");

    }
}
