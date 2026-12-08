package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public abstract class FileCommand extends RepositoryCommand {

    protected final FileBusinessInterface fileService;

    protected final TranslationsBusinessInterface translationsModel;

    protected FileCommand(String name, FileBusinessInterface fileService, TranslationsBusinessInterface translationsModel) {
        super(name);
        this.fileService = fileService;
        this.translationsModel = translationsModel;
    }

    protected List<String> forEachFile(List<String> names, Function<String, List<String>> action) {
        List<String> output = new ArrayList<>();

        for (String name : names) {
            try {
                output.addAll(action.apply(name));
            } catch (MiniGitException e) {
                output.add(this.translationsModel.translate(e));
            }
        }

        return output;
    }

    protected List<String> forEachFile(List<String> names, Consumer<String> action, String successKey) {
        return this.forEachFile(names, name -> {
            action.accept(name);
            return List.of(this.translationsModel.translate(successKey, name));
        });
    }
}
