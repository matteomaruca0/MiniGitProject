package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import com.google.inject.Inject;

import java.util.List;

public class CatCommand extends FileCommand {

    @Inject
    protected CatCommand(FileBusinessInterface fileService, TranslationsBusinessInterface translationsModel) {
        super("cat", fileService, translationsModel);
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        return this.forEachFile(command.arguments(), name -> this.fileService.readContent(name).lines().toList());
    }
}
