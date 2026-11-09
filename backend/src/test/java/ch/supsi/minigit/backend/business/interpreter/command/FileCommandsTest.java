package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.interpreter.Client;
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
        return new TranslationsModel(TranslationsPropertiesDataAccess.getInstance(), language) {};
    }

    // a handler with the filesystem commands in the given language, on the single repository model of the file service
    private static CommandHandler handler(String language) {
        TranslationsBusinessInterface translations = translations(language);

        CommandRegistry registry = new CommandRegistry() {};
        registry.register(new TouchCommand(FileService.getInstance(), translations));
        registry.register(new RmCommand(FileService.getInstance(), translations));
        registry.register(new LsCommand(FileService.getInstance(), translations));
        registry.register(new CatCommand(FileService.getInstance(), translations));

        return new CommandHandler(CommandParser.getInstance(), registry, RepositoryModel.getInstance(), translations) {};
    }

    private static List<String> output(String commandLine, Client client) {
        return handler("en-US").execute(commandLine, client).output();
    }

    @BeforeEach
    void setUp() {
        this.repository = new Repository("minigit");
        this.branch = this.repository.getCurrentBranch();
        RepositoryModel.getInstance().setCurrentRepository(this.repository);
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
        for (Client client : Client.values()) {
            this.setUp();

            assertEquals(List.of("File 'a.txt' created", "File 'my file.txt' created"),
                    output("touch a.txt \"my file.txt\"", client), "touch in the " + client);

            assertEquals(List.of("a.txt", "my file.txt"), this.fileNames());
            assertTrue(this.branch.getFiles().stream().allMatch(file -> file.getContentFile().isEmpty()));
            assertTrue(this.repository.hasUnsavedChanges());
        }
    }

    @Test
    void touchingAFileThatExistsPrintsItAndAddsTheOthers() {
        File existing = this.file("a.txt");
        existing.setContentFile("content");

        assertEquals(List.of("File 'a.txt' already exists", "File 'b.txt' created"), output("touch a.txt b.txt", Client.GUI));

        assertEquals(List.of("a.txt", "b.txt"), this.fileNames());
        assertEquals("content", existing.getContentFile());
    }

    @Test
    void touchingTheSameFileTwicePrintsThatItExists() {
        assertEquals(List.of("File 'a.txt' created", "File 'a.txt' already exists"), output("touch a.txt a.txt", Client.CLI));

        assertEquals(List.of("a.txt"), this.fileNames());
    }

    @Test
    void touchPrintsATooLongNameAndAddsTheOthers() {
        String tooLong = "a".repeat(File.MAX_NAME_LENGTH + 1);

        assertEquals(List.of("Invalid name '" + tooLong + "'", "File 'b.txt' created"), output("touch " + tooLong + " b.txt", Client.CLI));

        assertEquals(List.of("b.txt"), this.fileNames());
    }

    @Test
    void theFeedbackOfTouchAndRmIsTranslated() {
        this.file("a.txt");

        assertEquals(List.of("Il file 'a.txt' esiste già", "File 'b.txt' creato"),
                handler("it-CH").execute("touch a.txt b.txt", Client.CLI).output());
        assertEquals(List.of("File 'a.txt' eliminato"), handler("it-CH").execute("rm a.txt", Client.CLI).output());
    }

    // RM

    @Test
    void rmRemovesFilesWithAFeedbackForEachInBothClients() {
        for (Client client : Client.values()) {
            this.setUp();
            this.file("a.txt");
            this.file("b.txt");
            this.file("c.txt");

            assertEquals(List.of("File 'a.txt' deleted", "File 'c.txt' deleted"), output("rm a.txt c.txt", client), "rm in the " + client);

            assertEquals(List.of("b.txt"), this.fileNames());
            assertTrue(this.repository.hasUnsavedChanges());
        }
    }

    @Test
    void removingAMissingFilePrintsItAndRemovesTheOthers() {
        this.file("a.txt");
        this.file("b.txt");

        assertEquals(List.of("File 'missing.txt' not found", "File 'b.txt' deleted"), output("rm missing.txt b.txt", Client.GUI));

        assertEquals(List.of("a.txt"), this.fileNames());
    }

    @Test
    void aFileRemovedWithRmCanBeTouchedAgainEmpty() {
        this.file("a.txt").setContentFile("content");

        output("rm a.txt", Client.CLI);
        output("touch a.txt", Client.CLI);

        assertEquals("", this.branch.getFiles().getFirst().getContentFile());
    }

    // LS

    @Test
    void lsWithoutFilesListsAllTheFilesInAlphabeticalOrder() {
        this.file("c.txt");
        this.file("a.txt");
        this.file("b.txt");

        assertEquals(List.of("a.txt", "b.txt", "c.txt"), output("ls", Client.CLI));
    }

    @Test
    void lsWithFilesListsOnlyThoseAfterTheMissingOnes() {
        this.file("a.txt");
        this.file("b.txt");
        this.file("c.txt");

        assertEquals(List.of("File 'missing.txt' not found", "a.txt", "c.txt"), output("ls c.txt missing.txt a.txt", Client.CLI));
    }

    @Test
    void lsListsAFileGivenTwiceOnce() {
        this.file("a.txt");

        assertEquals(List.of("a.txt"), output("ls a.txt a.txt", Client.CLI));
        assertEquals(List.of("File 'x' not found"), output("ls x x", Client.CLI));
    }

    @Test
    void lsOfAnEmptyBranchPrintsNothing() {
        assertTrue(output("ls", Client.CLI).isEmpty());
        assertTrue(output("ls -l", Client.CLI).isEmpty());
    }

    @Test
    void lsDoesNotChangeTheRepository() {
        this.file("a.txt");

        output("ls -l", Client.CLI);

        assertFalse(this.repository.hasUnsavedChanges());
    }

    @Test
    void lsListsTheFilesInBothClients() {
        this.file("b.txt");
        this.file("a.txt");

        for (Client client : Client.values()) {
            assertEquals(List.of("a.txt", "b.txt"), output("ls", client), "ls in the " + client);
            assertEquals(List.of("never committed  a.txt"), output("ls -l a.txt", client), "ls -l in the " + client);
        }
    }

    @Test
    void lsLongShowsTheFileWithPendingEditsAsUnsavedUntilItIsSavedOrReset() {
        this.file("a.txt");
        FileService service = FileService.getInstance();

        // e.g. typed in the text editor of the GUI
        service.changeFileContent("a.txt", "pending");
        assertEquals(List.of("never committed  a.txt *"), output("ls -l", Client.GUI));

        service.resetFileContent("a.txt");
        assertEquals(List.of("never committed  a.txt"), output("ls -l", Client.GUI));

        service.changeFileContent("a.txt", "pending");
        service.saveFileContent(new SaveFileRequest("a.txt", "pending"));
        assertEquals(List.of("never committed  a.txt"), output("ls -l", Client.GUI));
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
        ), output("ls -l", Client.CLI));
    }

    @Test
    void theFlagOfLsCanFollowTheFiles() {
        this.file("a.txt").setLastCommit(LocalDateTime.of(2026, 11, 6, 14, 30));
        this.file("b.txt");

        assertEquals(List.of("11-06-2026 14:30  a.txt"), output("ls a.txt -l", Client.CLI));
    }

    @Test
    void lsLongIsTranslated() {
        this.file("a.txt").setLastCommit(LocalDateTime.of(2026, 11, 6, 14, 30));
        this.file("b.txt");

        assertEquals(List.of(
                "06-11-2026 14:30  a.txt",
                "mai committato    b.txt"
        ), handler("it-CH").execute("ls -l", Client.CLI).output());
    }

    // CAT

    @Test
    void catShowsTheContentOfTheFilesOneAfterTheOtherInBothClients() {
        this.file("a.txt", "first line\nsecond line");
        this.file("b.txt", "third line\r\n");

        for (Client client : Client.values()) {
            assertEquals(List.of("first line", "second line", "third line"), output("cat a.txt b.txt", client), "cat in the " + client);
        }
    }

    @Test
    void catOfAnEmptyFilePrintsNothing() {
        this.file("a.txt");

        assertTrue(output("cat a.txt", Client.CLI).isEmpty());
    }

    @Test
    void catPrintsAMissingFileAndShowsTheOthers() {
        this.file("a.txt", "hello");

        assertEquals(List.of("File 'missing.txt' not found", "hello"), output("cat missing.txt a.txt", Client.CLI));
        assertEquals(List.of("File 'missing.txt' non trovato"), handler("it-CH").execute("cat missing.txt", Client.CLI).output());
    }

    @Test
    void catShowsTheLastSavedContentWithoutThePendingEdits() {
        this.file("a.txt", "saved");

        // e.g. typed in the text editor of the GUI
        FileService.getInstance().changeFileContent("a.txt", "pending");

        assertEquals(List.of("saved"), output("cat a.txt", Client.GUI));
    }

    @Test
    void catDoesNotChangeTheRepository() {
        this.file("a.txt", "hello");

        output("cat a.txt", Client.CLI);

        assertFalse(this.repository.hasUnsavedChanges());
    }

    // REPOSITORY

    @Test
    void withoutAnOpenRepositoryNothingIsDone() {
        RepositoryModel.getInstance().setCurrentRepository(null);

        assertEquals(List.of("No repository is open"), output("touch a.txt", Client.GUI));
        assertEquals(List.of("No repository is open"), output("rm a.txt", Client.GUI));
        assertEquals(List.of("No repository is open"), output("ls", Client.CLI));
        assertEquals(List.of("No repository is open"), output("cat a.txt", Client.CLI));
    }
}
