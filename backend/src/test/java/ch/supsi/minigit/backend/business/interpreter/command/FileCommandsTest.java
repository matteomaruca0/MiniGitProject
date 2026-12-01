package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.interpreter.CommandHandler;
import ch.supsi.minigit.backend.business.interpreter.CommandParser;
import ch.supsi.minigit.backend.business.interpreter.CommandRegistry;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.backend.business.model.TranslationsModel;
import ch.supsi.minigit.backend.business.service.FileService;
import ch.supsi.minigit.backend.dataaccess.properties.TranslationsPropertiesDataAccess;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// touch, rm, ls and cat executed from the command lines of both clients, on the files of the real file service
class FileCommandsTest {

    private Repository repository;

    private Branch branch;

    // the real translations, to check the exact messages of the requirements;
    // the protected constructor is reached through an anonymous subclass
    private static TranslationsBusinessInterface translations(String language) {
        return new TranslationsModel(new TranslationsPropertiesDataAccess() {}, language) {};
    }

    // the model and the file service of the test: the commands and the test see the same open repository
    private final RepositoryModel repositoryModel = new RepositoryModel() {};

    private final FileService fileService = new FileService(this.repositoryModel) {};

    // a handler with the filesystem commands in the given language, on the repository model of the file service
    private CommandHandler handler(String language) {
        TranslationsBusinessInterface translations = translations(language);

        CommandRegistry registry = new CommandRegistry() {};
        registry.register(new TouchCommand(this.fileService, translations));
        registry.register(new RmCommand(this.fileService, translations));
        registry.register(new LsCommand(this.fileService, translations));
        registry.register(new CatCommand(this.fileService, translations));

        return new CommandHandler(new CommandParser() {}, registry, this.repositoryModel, translations) {};
    }

    private List<String> output(String commandLine) {
        return this.handler("en-US").execute(commandLine);
    }

    @BeforeEach
    void setUp() {
        this.repository = new Repository("minigit");
        this.branch = this.repository.getCurrentBranch();
        this.repositoryModel.setCurrentRepository(this.repository);
    }

    private List<String> fileNames() {
        return this.branch.getFiles().stream().map(File::getNameFile).sorted().toList();
    }

    private File file(String name) {
        return this.file(name, "");
    }

    // a file whose content is saved
    private File file(String name, String content) {
        File file = new File(name, content, this.branch);
        this.branch.addFile(file);
        return file;
    }

    // TOUCH

    @Test
    void touchAddsEmptyFilesWithAFeedbackForEachInBothClients() {
        this.setUp();

        assertEquals(List.of("File 'a.txt' created", "File 'my file.txt' created"),
                output("touch a.txt \"my file.txt\""));

        assertEquals(List.of("a.txt", "my file.txt"), this.fileNames());
        assertTrue(this.branch.getFiles().stream().allMatch(file -> file.getContentFile().isEmpty()));
        assertTrue(this.repository.hasUnsavedChanges());
    }

    @Test
    void touchingAFileThatExistsPrintsItAndAddsTheOthers() {
        File existing = this.file("a.txt");
        existing.setContentFile("content");

        assertEquals(List.of("File 'a.txt' already exists", "File 'b.txt' created"), output("touch a.txt b.txt"));

        assertEquals(List.of("a.txt", "b.txt"), this.fileNames());
        assertEquals("content", existing.getContentFile());
    }

    @Test
    void touchingTheSameFileTwicePrintsThatItExists() {
        assertEquals(List.of("File 'a.txt' created", "File 'a.txt' already exists"), output("touch a.txt a.txt"));

        assertEquals(List.of("a.txt"), this.fileNames());
    }

    @Test
    void touchPrintsATooLongNameAndAddsTheOthers() {
        String tooLong = "a".repeat(File.MAX_NAME_LENGTH + 1);

        assertEquals(List.of("Invalid name '" + tooLong + "'", "File 'b.txt' created"), output("touch " + tooLong + " b.txt"));

        assertEquals(List.of("b.txt"), this.fileNames());
    }

    @Test
    void theFeedbackOfTouchAndRmIsTranslated() {
        this.file("a.txt");

        assertEquals(List.of("Il file 'a.txt' esiste già", "File 'b.txt' creato"),
                handler("it-CH").execute("touch a.txt b.txt"));
        assertEquals(List.of("File 'a.txt' eliminato"), handler("it-CH").execute("rm a.txt"));
    }

    // RM

    @Test
    void rmRemovesFilesWithAFeedbackForEachInBothClients() {
        this.setUp();
        this.file("a.txt");
        this.file("b.txt");
        this.file("c.txt");

        assertEquals(List.of("File 'a.txt' deleted", "File 'c.txt' deleted"), output("rm a.txt c.txt"));

        assertEquals(List.of("b.txt"), this.fileNames());
        assertTrue(this.repository.hasUnsavedChanges());

    }

    @Test
    void removingAMissingFilePrintsItAndRemovesTheOthers() {
        this.file("a.txt");
        this.file("b.txt");

        assertEquals(List.of("File 'missing.txt' not found", "File 'b.txt' deleted"), output("rm missing.txt b.txt"));

        assertEquals(List.of("a.txt"), this.fileNames());
    }

    @Test
    void aFileRemovedWithRmCanBeTouchedAgainEmpty() {
        this.file("a.txt").setContentFile("content");

        output("rm a.txt");
        output("touch a.txt");

        assertEquals("", this.branch.getFiles().getFirst().getContentFile());
    }

    // LS

    @Test
    void lsWithoutFilesListsAllTheFilesInAlphabeticalOrder() {
        this.file("c.txt");
        this.file("a.txt");
        this.file("b.txt");

        assertEquals(List.of("a.txt", "b.txt", "c.txt"), output("ls"));
    }

    @Test
    void lsWithFilesListsOnlyThoseAfterTheMissingOnes() {
        this.file("a.txt");
        this.file("b.txt");
        this.file("c.txt");

        assertEquals(List.of("File 'missing.txt' not found", "a.txt", "c.txt"), output("ls c.txt missing.txt a.txt"));
    }

    @Test
    void lsListsAFileGivenTwiceOnce() {
        this.file("a.txt");

        assertEquals(List.of("a.txt"), output("ls a.txt a.txt"));
        assertEquals(List.of("File 'x' not found"), output("ls x x"));
    }

    @Test
    void lsOfAnEmptyBranchPrintsNothing() {
        assertTrue(output("ls").isEmpty());
        assertTrue(output("ls -l").isEmpty());
    }

    @Test
    void lsDoesNotChangeTheRepository() {
        this.file("a.txt");

        output("ls -l");

        assertFalse(this.repository.hasUnsavedChanges());
    }

    @Test
    void lsListsTheFilesInBothClients() {
        this.file("b.txt");
        this.file("a.txt");

        assertEquals(List.of("a.txt", "b.txt"), output("ls"));
        assertEquals(List.of("never committed  a.txt"), output("ls -l a.txt"));
    }

    @Test
    void lsLongShowsTheFileWithPendingEditsAsUnsavedUntilItIsSavedOrReset() {
        this.file("a.txt");

        // e.g. typed in the text editor of the GUI
        this.fileService.changeFileContent("a.txt", "pending");
        assertEquals(List.of("never committed  a.txt *"), output("ls -l"));

        this.fileService.resetFileContent("a.txt");
        assertEquals(List.of("never committed  a.txt"), output("ls -l"));

        this.fileService.changeFileContent("a.txt", "pending");
        this.fileService.saveFileContent(new SaveFileRequest("a.txt", "pending"));
        assertEquals(List.of("never committed  a.txt"), output("ls -l"));
    }

    @Test
    void lsLongPrintsTheLastCommitAndAnAsteriskForTheUnsavedFiles() {
        this.file("committed.txt").setLastCommit(LocalDateTime.of(2026, 11, 6, 14, 30));
        this.file("new.txt");
        File unsaved = this.file("unsaved.txt");
        unsaved.setLastCommit(LocalDateTime.of(2025, 1, 2, 9, 5));
        unsaved.setContentFile("pending content");

        assertEquals(List.of(
                "11-06-2026 14:30  committed.txt",
                "never committed   new.txt",
                "01-02-2025 09:05  unsaved.txt *"
        ), output("ls -l"));
    }

    @Test
    void theFlagOfLsCanFollowTheFiles() {
        this.file("a.txt").setLastCommit(LocalDateTime.of(2026, 11, 6, 14, 30));
        this.file("b.txt");

        assertEquals(List.of("11-06-2026 14:30  a.txt"), output("ls a.txt -l"));
    }

    @Test
    void lsLongIsTranslated() {
        this.file("a.txt").setLastCommit(LocalDateTime.of(2026, 11, 6, 14, 30));
        this.file("b.txt");

        assertEquals(List.of(
                "06-11-2026 14:30  a.txt",
                "mai committato    b.txt"
        ), handler("it-CH").execute("ls -l"));
    }

    // CAT

    @Test
    void catShowsTheContentOfTheFilesOneAfterTheOtherInBothClients() {
        this.file("a.txt", "first line\nsecond line");
        this.file("b.txt", "third line\r\n");

        assertEquals(List.of("first line", "second line", "third line"), output("cat a.txt b.txt"));
    }

    @Test
    void catOfAnEmptyFilePrintsNothing() {
        this.file("a.txt");

        assertTrue(output("cat a.txt").isEmpty());
    }

    @Test
    void catPrintsAMissingFileAndShowsTheOthers() {
        this.file("a.txt", "hello");

        assertEquals(List.of("File 'missing.txt' not found", "hello"), output("cat missing.txt a.txt"));
        assertEquals(List.of("File 'missing.txt' non trovato"), handler("it-CH").execute("cat missing.txt"));
    }

    @Test
    void catShowsTheLastSavedContentWithoutThePendingEdits() {
        this.file("a.txt", "saved");

        // e.g. typed in the text editor of the GUI
        this.fileService.changeFileContent("a.txt", "pending");

        assertEquals(List.of("saved"), output("cat a.txt"));
    }

    @Test
    void catDoesNotChangeTheRepository() {
        this.file("a.txt", "hello");

        output("cat a.txt");

        assertFalse(this.repository.hasUnsavedChanges());
    }

    // REPOSITORY

    @Test
    void withoutAnOpenRepositoryNothingIsDone() {
        this.repositoryModel.setCurrentRepository(null);

        assertEquals(List.of("No repository is open"), output("touch a.txt"));
        assertEquals(List.of("No repository is open"), output("rm a.txt"));
        assertEquals(List.of("No repository is open"), output("ls"));
        assertEquals(List.of("No repository is open"), output("cat a.txt"));
    }
}
