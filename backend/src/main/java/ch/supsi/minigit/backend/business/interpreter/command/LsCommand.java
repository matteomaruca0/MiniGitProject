package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import com.google.inject.Inject;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class LsCommand extends FileCommand {

    private static final String LONG_FLAG = "-l";

    // the same marker of the file manager of the GUI
    private static final String UNSAVED_MARKER = " *";

    private static final String COLUMN_SEPARATOR = "  ";

    // allows tests to use their own models
    @Inject
    protected LsCommand(FileBusinessInterface fileService, TranslationsBusinessInterface translationsModel) {
        super("ls", fileService, translationsModel);
    }

    @Override
    public List<String> execute(ParsedCommand command) {
        List<String> names = command.arguments();
        List<File> files = this.fileService.listFiles(names.toArray(String[]::new));

        // like in a terminal, the errors come before the listed files
        Set<String> found = files.stream().map(File::getNameFile).collect(Collectors.toSet());
        List<String> output = new ArrayList<>(names.stream()
                .distinct()
                .filter(name -> !found.contains(name))
                .map(name -> this.translationsModel.translate(new FileNotFoundException(name)))
                .toList());

        output.addAll(command.hasFlag(LONG_FLAG) ? this.longFormat(files) : files.stream().map(File::getNameFile).toList());


        return output;
    }

    // the dates are aligned in a column, also if "never committed" is longer or shorter than a date in the language of the user
    private List<String> longFormat(List<File> files) {
        List<String> lastCommits = files.stream().map(this::lastCommit).toList();
        int width = lastCommits.stream().mapToInt(String::length).max().orElse(0);

        List<String> lines = new ArrayList<>();
        for (int i = 0; i < files.size(); i++) {
            File file = files.get(i);
            String lastCommit = lastCommits.get(i);
            String name = this.fileService.hasPendingEdits(file) ? file.getNameFile() + UNSAVED_MARKER : file.getNameFile();
            lines.add(lastCommit + " ".repeat(width - lastCommit.length()) + COLUMN_SEPARATOR + name);
        }

        return lines;
    }

    // the date of the last commit in the time zone of the user, translated like the other dates
    private String lastCommit(File file) {
        if (file.getLastCommit() == null) {
            return this.translationsModel.translate("file.list.neverCommitted");
        }

        return this.translationsModel.translate("file.list.lastCommit", file.getLastCommit().atZone(ZoneId.systemDefault()).toInstant());
    }
}
