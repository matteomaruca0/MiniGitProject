package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import ch.supsi.minigit.backend.business.model.TranslationsModel;
import ch.supsi.minigit.backend.business.service.FileService;

import java.util.List;

// cat FILE...: shows the last saved content of the files, one after the other like in a terminal.
// It is not in the commands of the requirements, but the CLI must do everything the GUI does except editing the files,
// and the GUI shows the content of a file in its text editor; a file that is not in the current branch prints
// File '<FILE>' not found
public class CatCommand extends FileCommand {

    public CatCommand() {
        this(FileService.getInstance(), TranslationsModel.getInstance());
    }

    // allows tests to use their own models
    protected CatCommand(FileBusinessInterface fileService, TranslationsBusinessInterface translationsModel) {
        super("cat", fileService, translationsModel);
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        // an empty file has no lines
        return this.forEachFile(command.arguments(), name -> this.fileService.readContent(name).lines().toList());
    }
}
