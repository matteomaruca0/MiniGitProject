package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A filesystem command ({@code touch}, {@code rm}, {@code ls} and {@code cat}): it works on the files of the current branch.
 * <p>
 * Like in a terminal, every file is handled on its own: an error on a file (e.g. {@code <FILE> already exists})
 * is shown, the other files are handled anyway.
 */
public abstract class FileCommand extends RepositoryCommand {

    protected final FileBusinessInterface fileService;

    protected final TranslationsBusinessInterface translationsModel;

    protected FileCommand(String name, FileBusinessInterface fileService, TranslationsBusinessInterface translationsModel) {
        super(name);
        this.fileService = fileService;
        this.translationsModel = translationsModel;
    }

    /**
     * The action on every file, in the given order: the output has the lines of every file, in the same order,
     * the ones given by the action or the translated error.
     */
    protected CommandResult forEachFile(List<String> names, Function<String, List<String>> action) {
        List<String> output = new ArrayList<>();

        for (String name : names) {
            try {
                output.addAll(action.apply(name));
            } catch (MiniGitException e) {
                output.add(this.translationsModel.translate(e));
            }
        }

        return CommandResult.of(output);
    }

    /**
     * The action on every file, in the given order: the output has a line for every file, in the same order,
     * the translated feedback of the success (e.g. {@code File 'a.txt' created}) or of the error.
     * <p>
     * The requirements give no feedback after a successful command, but touch and rm tell the user what they did,
     * like the "New file" and "Delete file" actions of the GUI.
     *
     * @param successKey the feedback of a file handled successfully, with the name of the file as argument
     */
    protected CommandResult forEachFile(List<String> names, Consumer<String> action, String successKey) {
        return this.forEachFile(names, name -> {
            action.accept(name);
            return List.of(this.translationsModel.translate(successKey, name));
        });
    }
}
