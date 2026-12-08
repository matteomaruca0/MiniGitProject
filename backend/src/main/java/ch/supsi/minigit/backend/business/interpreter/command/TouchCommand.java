package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import com.google.inject.Inject;

import java.util.List;

public class TouchCommand extends FileCommand {

    private static final String CREATED_KEY = "file.new.created";

    @Inject
    protected TouchCommand(FileBusinessInterface fileService, TranslationsBusinessInterface translationsModel) {
        super("touch", fileService, translationsModel);
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return this.forEachFile(command.arguments(), this.fileService::addFiles, CREATED_KEY);
    }
}
