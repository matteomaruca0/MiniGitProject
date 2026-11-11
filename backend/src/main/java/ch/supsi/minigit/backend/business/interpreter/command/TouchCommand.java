package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import ch.supsi.minigit.backend.business.model.TranslationsModel;
import ch.supsi.minigit.backend.business.service.FileService;

import java.util.List;

// touch FILE...: adds new empty files to the current branch, like "New file" of the GUI, with the same feedback;
// a file that already exists is not changed and prints <FILE> already exists (Q&A 17)
public class TouchCommand extends FileCommand {

    private static final String CREATED_KEY = "file.new.created";

    public TouchCommand() {
        this(FileService.getInstance(), TranslationsModel.getInstance());
    }

    // allows tests to use their own models
    protected TouchCommand(FileBusinessInterface fileService, TranslationsBusinessInterface translationsModel) {
        super("touch", fileService, translationsModel);
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return this.forEachFile(command.arguments(), this.fileService::addFiles, CREATED_KEY);
    }
}
