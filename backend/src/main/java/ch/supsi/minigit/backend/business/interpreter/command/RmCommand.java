package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import ch.supsi.minigit.backend.business.model.TranslationsModel;
import ch.supsi.minigit.backend.business.service.FileService;

import java.util.List;

// rm FILE...: removes files from the current branch, like "Delete file" of the GUI with the same feedback, but without
// asking to confirm, like in a terminal; a file that is not in the current branch prints File '<FILE>' not found
public class RmCommand extends FileCommand {

    private static final String DELETED_KEY = "file.deleted";

    public RmCommand() {
        this(FileService.getInstance(), TranslationsModel.getInstance());
    }

    // allows tests to use their own models
    protected RmCommand(FileBusinessInterface fileService, TranslationsBusinessInterface translationsModel) {
        super("rm", fileService, translationsModel);
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return this.forEachFile(command.arguments(), this.fileService::removeFiles, DELETED_KEY);
    }
}
