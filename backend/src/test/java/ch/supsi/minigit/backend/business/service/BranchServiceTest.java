package ch.supsi.minigit.backend.business.service;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.BranchAlreadyExistsException;
import ch.supsi.minigit.backend.business.exceptions.BranchDeleteItselfException;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.InvalidNameException;
import ch.supsi.minigit.backend.business.exceptions.MergeIntoItselfException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.UncommittedChangesException;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BranchServiceTest {

    private BranchService branchService;
    private FileService fileService;
    private RepositoryModel repositoryModel;

    @BeforeEach
    void setUp() {
        // the services share the model, as in the application
        repositoryModel = new RepositoryModel() {};
        branchService = new BranchService(repositoryModel);
        fileService = new FileService(repositoryModel);
    }

    @Test
    void listBranchesThrowsWhenNoRepositoryIsOpen() {
        assertThrows(NoRepositoryOpenException.class, () -> branchService.listBranches());
    }

    @Test
    void listBranchesReturnsBranchesWithCurrentOneMarked() {
        Repository repository = new Repository("minigit");
        Branch devBranch = new Branch("dev", repository);
        repository.addBranch(devBranch);
        repositoryModel.setCurrentRepository(repository);

        List<String> branches = branchService.listBranches();

        assertEquals(List.of("* main", "dev"), branches);
    }

    @Test
    void branchStatusThrowsWhenNoRepositoryIsOpen() {
        assertThrows(NoRepositoryOpenException.class, () -> branchService.addedFiles());
    }

    @Test
    void branchStatusReturnsAddedFilesWhenFilesAreNewlyCreated() {
        Repository repository = new Repository("minigit");
        repositoryModel.setCurrentRepository(repository);

        fileService.addFiles("file1.txt", "file2.txt");

        assertEquals(List.of("file1.txt", "file2.txt"), branchService.addedFiles());
        assertTrue(branchService.modifiedFiles().isEmpty());
        assertTrue(branchService.deletedFiles().isEmpty());
    }

    @Test
    void branchStatusReturnsModifiedFilesWhenCommittedFilesAreChanged() {
        Repository repository = new Repository("minigit");
        repositoryModel.setCurrentRepository(repository);

        fileService.addFiles("file1.txt");
        // commit changes
        repository.getCurrentBranch().commit("Initial commit", List.of("file1.txt"));

        // now modify file1.txt
        fileService.saveFileContent("file1.txt", "new content");

        assertTrue(branchService.addedFiles().isEmpty());
        assertEquals(List.of("file1.txt"), branchService.modifiedFiles());
        assertTrue(branchService.deletedFiles().isEmpty());
    }

    @Test
    void branchStatusReturnsDeletedFilesWhenCommittedFilesAreRemoved() {
        Repository repository = new Repository("minigit");
        repositoryModel.setCurrentRepository(repository);

        fileService.addFiles("file1.txt");
        // commit changes
        repository.getCurrentBranch().commit("Initial commit", List.of("file1.txt"));

        // remove file1.txt
        fileService.removeFiles("file1.txt");

        assertTrue(branchService.addedFiles().isEmpty());
        assertTrue(branchService.modifiedFiles().isEmpty());
        assertEquals(List.of("file1.txt"), branchService.deletedFiles());
    }

    @Test
    void branchStatusIsEmptyRightAfterACommitOfAllChanges() {
        Repository repository = new Repository("minigit");
        repositoryModel.setCurrentRepository(repository);

        // Add 2 files and commit
        fileService.addFiles("a.txt", "b.txt");
        repository.getCurrentBranch().commit("Commit 1", List.of("a.txt", "b.txt"));

        // Modify a.txt, delete b.txt, add c.txt
        fileService.saveFileContent("a.txt", "modified content");
        fileService.removeFiles("b.txt");
        fileService.addFiles("c.txt");

        assertEquals(List.of("c.txt"), branchService.addedFiles());
        assertEquals(List.of("a.txt"), branchService.modifiedFiles());
        assertEquals(List.of("b.txt"), branchService.deletedFiles());

        // Commit all changes
        repository.getCurrentBranch().commit("Commit all changes", List.of("a.txt", "b.txt", "c.txt"));

        // Acceptance criteria: Status is empty right after a commit of all changes
        assertTrue(branchService.addedFiles().isEmpty());
        assertTrue(branchService.modifiedFiles().isEmpty());
        assertTrue(branchService.deletedFiles().isEmpty());
    }

    @Test
    void branchCheckout(){
        RepositoryBusinessInterface repositoryModel = mock(RepositoryBusinessInterface.class);
        BranchService service = new BranchService(repositoryModel);

        Repository repository = new Repository("minigit");
        Branch devBranch = new Branch("dev", repository);
        repository.addBranch(devBranch);

        when(repositoryModel.getCurrentRepository()).thenReturn(repository);

        String result = service.checkout("dev");

        assertEquals("branch.checkout", result);
        assertEquals("dev", repository.getCurrentBranchName());
        assertSame(devBranch, repository.getCurrentBranch());
    }

    @Test
    void branchCheckoutWithModifications(){
        RepositoryBusinessInterface repositoryModel = mock(RepositoryBusinessInterface.class);
        BranchService service = new BranchService(repositoryModel);

        Repository repository = new Repository("minigit");
        Branch devBranch = new Branch("dev", repository);
        repository.addBranch(devBranch);

        Branch currentBranch = repository.getCurrentBranch();
        currentBranch.addFile(new File("file.txt", "", currentBranch));

        when(repositoryModel.getCurrentRepository()).thenReturn(repository);

        assertThrows(
                UncommittedChangesException.class,
                () -> service.checkout("dev")
        );

        assertEquals("main", repository.getCurrentBranchName());
    }

    @Test
    void branchCheckoutNotFoundBranch(){
        RepositoryBusinessInterface repositoryModel = mock(RepositoryBusinessInterface.class);
        BranchService service = new BranchService(repositoryModel);

        Repository repository = new Repository("minigit");

        when(repositoryModel.getCurrentRepository()).thenReturn(repository);

        BranchNotFoundException exception = assertThrows(
                BranchNotFoundException.class,
                () -> service.checkout("dev")
        );

        assertArrayEquals(
                new Object[]{"dev"},
                exception.getMessageArguments()
        );
        assertEquals("main", repository.getCurrentBranchName());
    }

    @Test
    void branchCheckoutThrowsWhenNoRepositoryIsOpen() {
        RepositoryBusinessInterface repositoryModel = mock(RepositoryBusinessInterface.class);
        BranchService service = new BranchService(repositoryModel);

        when(repositoryModel.getCurrentRepository()).thenReturn(null);

        assertThrows(
                NoRepositoryOpenException.class,
                () -> service.checkout("dev")
        );
    }

    @Test
    void branchCheckoutNewBranch(){
        RepositoryBusinessInterface repositoryModel = mock(RepositoryBusinessInterface.class);
        BranchService service = new BranchService(repositoryModel);

        Repository repository = new Repository("minigit");
        Branch currentBranch = repository.getCurrentBranch();
        File file = new File("file.txt", "content", currentBranch);
        currentBranch.addFile(file);
        currentBranch.commit("Initial commit", List.of("file.txt"));

        when(repositoryModel.getCurrentRepository()).thenReturn(repository);

        String result = service.newBranch("dev");

        assertEquals("branch.new", result);
        assertEquals("main", repository.getCurrentBranchName());
        assertEquals(List.of("main", "dev"),
                repository.getBranches().stream().map(Branch::getNameBranch).toList());

        Branch newBranch = repository.findBranchByName("dev").orElseThrow();
        assertNotSame(currentBranch, newBranch);
        assertEquals("dev", newBranch.getNameBranch());
        assertEquals(1, newBranch.getFiles().size());

        File copiedFile = newBranch.getFiles().getFirst();
        assertNotSame(file, copiedFile);
        assertEquals(file.getNameFile(), copiedFile.getNameFile());
        assertEquals(file.getContentFile(), copiedFile.getContentFile());
        assertEquals(file.getSavedContent(), copiedFile.getSavedContent());
        assertEquals(file.getCommittedContent(), copiedFile.getCommittedContent());
        assertSame(newBranch, copiedFile.getBranch());
    }

    @Test
    void branchCheckoutNewBranchThrowsWithPendingModifications() {
        RepositoryBusinessInterface repositoryModel = mock(RepositoryBusinessInterface.class);
        BranchService service = new BranchService(repositoryModel);

        Repository repository = new Repository("minigit");
        Branch currentBranch = repository.getCurrentBranch();
        currentBranch.addFile(new File("file.txt", "content", currentBranch));

        when(repositoryModel.getCurrentRepository()).thenReturn(repository);

        assertThrows(
                UncommittedChangesException.class,
                () -> service.newBranch("dev")
        );

        assertEquals(List.of("main"),
                repository.getBranches().stream().map(Branch::getNameBranch).toList());
        assertEquals("main", repository.getCurrentBranchName());
    }

    @Test
    void branchCheckoutNewBranchThrowsWhenNoRepositoryIsOpen() {
        RepositoryBusinessInterface repositoryModel = mock(RepositoryBusinessInterface.class);
        BranchService service = new BranchService(repositoryModel);

        when(repositoryModel.getCurrentRepository()).thenReturn(null);

        assertThrows(
                NoRepositoryOpenException.class,
                () -> service.newBranch("dev")
        );
    }

    @Test
    void newBranchThrowsForAnExistingBranchWithoutAddingIt() {
        // creare un branch con un nome già esistente da errore
        RepositoryBusinessInterface repositoryModel = mock(RepositoryBusinessInterface.class);
        BranchService service = new BranchService(repositoryModel);

        Repository repository = new Repository("minigit");
        repository.addBranch(new Branch("dev", repository));

        when(repositoryModel.getCurrentRepository()).thenReturn(repository);

        BranchAlreadyExistsException exception = assertThrows(
                BranchAlreadyExistsException.class,
                () -> service.newBranch("dev")
        );

        assertArrayEquals(new Object[]{"dev"}, exception.getMessageArguments());
        assertEquals(List.of("main", "dev"),
                repository.getBranches().stream().map(Branch::getNameBranch).toList());
    }

    @Test
    void mergeBranchDoesNotShareFilesWithTheSourceBranch() {
        // se un file non è committato il merge non va
        RepositoryBusinessInterface repositoryModel = mock(RepositoryBusinessInterface.class);
        BranchService service = new BranchService(repositoryModel);

        Repository repository = new Repository("minigit");
        Branch dev = new Branch("dev", repository);
        dev.addFile(new File("a.txt", "dev content", dev));
        dev.commit("dev commit", List.of("a.txt"));
        repository.addBranch(dev);

        when(repositoryModel.getCurrentRepository()).thenReturn(repository);

        service.mergeBranch("dev");

        Branch main = repository.getCurrentBranch();
        File merged = main.getFiles().getFirst();
        assertNotSame(dev.getFiles().getFirst(), merged);
        assertSame(main, merged.getBranch());

        // a change on main after the merge does not touch dev
        merged.setContentFile("changed on main");
        assertEquals("dev content", contentOf(dev, "a.txt"));
    }


    @Test
    void mergeBranchThrowsForAnUnknownBranch() {
        // merge in un branch che non esiste da errore
        RepositoryBusinessInterface repositoryModel = mock(RepositoryBusinessInterface.class);
        BranchService service = new BranchService(repositoryModel);

        Repository repository = new Repository("minigit");

        when(repositoryModel.getCurrentRepository()).thenReturn(repository);

        BranchNotFoundException exception = assertThrows(
                BranchNotFoundException.class,
                () -> service.mergeBranch("dev")
        );
        assertArrayEquals(new Object[]{"dev"}, exception.getMessageArguments());
    }

    @Test
    void newBranchThrowsForBlankOrTooLongNamesWithoutAddingThem() {
        // creare branch con nomi vuoti o lunghi da errore
        RepositoryBusinessInterface repositoryModel = mock(RepositoryBusinessInterface.class);
        BranchService service = new BranchService(repositoryModel);

        Repository repository = new Repository("minigit");

        when(repositoryModel.getCurrentRepository()).thenReturn(repository);

        assertThrows(InvalidNameException.class, () -> service.newBranch(""));
        assertThrows(InvalidNameException.class, () -> service.newBranch("   "));
        assertThrows(InvalidNameException.class, () -> service.newBranch(null));
        assertThrows(InvalidNameException.class, () -> service.newBranch("a".repeat(Branch.MAX_NAME_LENGTH + 1)));

        assertEquals(List.of("main"),
                repository.getBranches().stream().map(Branch::getNameBranch).toList());
    }

    @Test
    void mergeBranchThrowsWhenMergingTheCurrentBranchIntoItself() {
        // non puoi mergiare dentro te stesso
        RepositoryBusinessInterface repositoryModel = mock(RepositoryBusinessInterface.class);
        BranchService service = new BranchService(repositoryModel);

        Repository repository = new Repository("minigit");
        Branch main = repository.getCurrentBranch();
        File file = new File("a.txt", "content", main);
        main.addFile(file);
        main.commit("initial commit", List.of("a.txt"));

        when(repositoryModel.getCurrentRepository()).thenReturn(repository);

        MergeIntoItselfException exception = assertThrows(
                MergeIntoItselfException.class,
                () -> service.mergeBranch("main")
        );

        assertArrayEquals(new Object[]{"main"}, exception.getMessageArguments());
        assertSame(file, main.getFiles().getFirst());
        assertEquals("initial commit", main.getLastCommitMessage());
    }

    @Test
    void mergeBranchThrowsWhenNoRepositoryIsOpen() {
        //merge senza repo aperta da errore
        RepositoryBusinessInterface repositoryModel = mock(RepositoryBusinessInterface.class);
        BranchService service = new BranchService(repositoryModel);

        when(repositoryModel.getCurrentRepository()).thenReturn(null);

        assertThrows(NoRepositoryOpenException.class, () -> service.mergeBranch("dev"));
    }

    @Test
    void deleteBranchRemovesTheBranchAndMarksUnsavedChanges() {
        Repository repository = new Repository("minigit");
        repository.addBranch(new Branch("dev", repository));
        repositoryModel.setCurrentRepository(repository);
        repository.clearUnsavedChanges();

        String result = branchService.deleteBranch("dev");

        assertEquals("branch.delete", result);
        assertTrue(repository.findBranchByName("dev").isEmpty());
        assertEquals(List.of("* main"), branchService.listBranches());
        assertTrue(repository.hasUnsavedChanges());
    }

    @Test
    void deleteBranchThrowsWhenDeletingTheCurrentBranch() {
        Repository repository = new Repository("minigit");
        repositoryModel.setCurrentRepository(repository);

        assertThrows(BranchDeleteItselfException.class, () -> branchService.deleteBranch("main"));
        assertTrue(repository.findBranchByName("main").isPresent());
    }

    @Test
    void deleteBranchThrowsForAnUnknownBranch() {
        Repository repository = new Repository("minigit");
        repositoryModel.setCurrentRepository(repository);

        assertThrows(BranchNotFoundException.class, () -> branchService.deleteBranch("ghost"));
    }

    @Test
    void deleteBranchThrowsForBlankOrTooLongNames() {
        Repository repository = new Repository("minigit");
        repositoryModel.setCurrentRepository(repository);

        assertThrows(InvalidNameException.class, () -> branchService.deleteBranch(" "));
        assertThrows(InvalidNameException.class, () -> branchService.deleteBranch("a".repeat(Branch.MAX_NAME_LENGTH + 1)));
    }

    @Test
    void deleteBranchThrowsWhenNoRepositoryIsOpen() {
        assertThrows(NoRepositoryOpenException.class, () -> branchService.deleteBranch("dev"));
    }

    private static String contentOf(Branch branch, String fileName) {
        return branch.getFiles().stream()
                .filter(file -> file.getNameFile().equals(fileName))
                .findFirst()
                .orElseThrow()
                .getContentFile();
    }

}
