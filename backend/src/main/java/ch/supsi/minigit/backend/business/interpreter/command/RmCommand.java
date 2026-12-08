package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import com.google.inject.Inject;

import java.util.List;

public class RmCommand extends FileCommand {

    private static final String DELETED_KEY = "file.deleted";

    @Inject
    protected RmCommand(FileBusinessInterface fileService, TranslationsBusinessInterface translationsModel) {
        super("rm", fileService, translationsModel);
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return this.forEachFile(command.arguments(), this.fileService::removeFiles, DELETED_KEY);
    }
}
