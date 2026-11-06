package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.dto.FileItemDTO;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;
import ch.supsi.minigit.backend.business.model.TranslationsModel;
import ch.supsi.minigit.backend.business.service.FileService;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * {@code ls [-l] [FILE...]} (in both clients, see {@link ch.supsi.minigit.backend.business.interpreter.CommandSynopsis#isCliOnly()}): lists the files of the current branch,
 * one per line in alphabetical order; all of them without files, otherwise only the given ones, after an error for each
 * given file that is not in the current branch.
 * <p>
 * With {@code -l} (Q&A 16) every line also has the date of the last commit of the file and an asterisk ({@code *})
 * next to the name of an unsaved file (e.g. the one edited in the GUI), like the file manager of the GUI:
 * e.g. {@code 11-06-2026 14:30  a.txt *}.
 */
public class LsCommand extends FileCommand {

    private static final String LONG_FLAG = "-l";

    // the same marker of the file manager of the GUI
    private static final String UNSAVED_MARKER = " *";

    private static final String COLUMN_SEPARATOR = "  ";

    public LsCommand() {
        this(FileService.getInstance(), TranslationsModel.getInstance());
    }

    // allows tests to use their own models
    protected LsCommand(FileBusinessInterface fileService, TranslationsBusinessInterface translationsModel) {
        super("ls", fileService, translationsModel);
    }

    @Override
    public CommandResult execute(ParsedCommand command, Client client) {
        List<String> names = command.arguments();
        List<FileItemDTO> files = this.fileService.listFiles(names.toArray(String[]::new));

        // like in a terminal, the errors come before the listed files
        Set<String> found = files.stream().map(FileItemDTO::name).collect(Collectors.toSet());
        List<String> output = new ArrayList<>(names.stream()
                .distinct()
                .filter(name -> !found.contains(name))
                .map(name -> this.translationsModel.translate(new FileNotFoundException(name)))
                .toList());

        output.addAll(command.hasFlag(LONG_FLAG) ? this.longFormat(files) : files.stream().map(FileItemDTO::name).toList());

        return CommandResult.of(output);
    }

    // the dates are aligned in a column, also if "never committed" is longer or shorter than a date in the language of the user
    private List<String> longFormat(List<FileItemDTO> files) {
        List<String> lastCommits = files.stream().map(this::lastCommit).toList();
        int width = lastCommits.stream().mapToInt(String::length).max().orElse(0);

        List<String> lines = new ArrayList<>();
        for (int i = 0; i < files.size(); i++) {
            FileItemDTO file = files.get(i);
            String lastCommit = lastCommits.get(i);
            String name = file.unsaved() ? file.name() + UNSAVED_MARKER : file.name();
            lines.add(lastCommit + " ".repeat(width - lastCommit.length()) + COLUMN_SEPARATOR + name);
        }

        return lines;
    }

    // the date of the last commit in the time zone of the user, translated like the other dates
    private String lastCommit(FileItemDTO file) {
        if (file.lastCommit() == null) {
            return this.translationsModel.translate("file.list.neverCommitted");
        }

        return this.translationsModel.translate("file.list.lastCommit", file.lastCommit().atZone(ZoneId.systemDefault()).toInstant());
    }
}
