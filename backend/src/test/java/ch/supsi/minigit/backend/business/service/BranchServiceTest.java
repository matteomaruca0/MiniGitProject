package ch.supsi.minigit.backend.business.service;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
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
        repositoryModel = RepositoryModel.getInstance();
        repositoryModel.setCurrentRepository(null);
        branchService = BranchService.getInstance();
        fileService = FileService.getInstance();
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
        assertThrows(NoRepositoryOpenException.class, () -> branchService.branchStatus());
    }

    @Test
    void branchStatusReturnsAddedFilesWhenFilesAreNewlyCreated() {
        Repository repository = new Repository("minigit");
        repositoryModel.setCurrentRepository(repository);

        fileService.addFiles("file1.txt", "file2.txt");

        BranchStatusDTO status = branchService.branchStatus();
        assertEquals(List.of("file1.txt", "file2.txt"), status.addedFiles());
        assertTrue(status.modifiedFiles().isEmpty());
        assertTrue(status.deletedFiles().isEmpty());
    }

    @Test
    void branchStatusReturnsModifiedFilesWhenCommittedFilesAreChanged() {
        Repository repository = new Repository("minigit");
        repositoryModel.setCurrentRepository(repository);

        fileService.addFiles("file1.txt");
        // commit changes
        repository.getCurrentBranch().commit("Initial commit", List.of("file1.txt"));

        // now modify file1.txt
        fileService.saveFileContent(new SaveFileRequest("file1.txt", "new content"));

        BranchStatusDTO status = branchService.branchStatus();
        assertTrue(status.addedFiles().isEmpty());
        assertEquals(List.of("file1.txt"), status.modifiedFiles());
        assertTrue(status.deletedFiles().isEmpty());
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

        BranchStatusDTO status = branchService.branchStatus();
        assertTrue(status.addedFiles().isEmpty());
        assertTrue(status.modifiedFiles().isEmpty());
        assertEquals(List.of("file1.txt"), status.deletedFiles());
    }

    @Test
    void branchStatusIsEmptyRightAfterACommitOfAllChanges() {
        Repository repository = new Repository("minigit");
        repositoryModel.setCurrentRepository(repository);

        // Add 2 files and commit
        fileService.addFiles("a.txt", "b.txt");
        repository.getCurrentBranch().commit("Commit 1", List.of("a.txt", "b.txt"));

        // Modify a.txt, delete b.txt, add c.txt
        fileService.saveFileContent(new SaveFileRequest("a.txt", "modified content"));
        fileService.removeFiles("b.txt");
        fileService.addFiles("c.txt");

        BranchStatusDTO beforeCommit = branchService.branchStatus();
        assertEquals(List.of("c.txt"), beforeCommit.addedFiles());
        assertEquals(List.of("a.txt"), beforeCommit.modifiedFiles());
        assertEquals(List.of("b.txt"), beforeCommit.deletedFiles());

        // Commit all changes
        repository.getCurrentBranch().commit("Commit all changes", List.of("a.txt", "b.txt", "c.txt"));

        // Acceptance criteria: Status is empty right after a commit of all changes
        BranchStatusDTO afterCommit = branchService.branchStatus();
        assertTrue(afterCommit.addedFiles().isEmpty());
        assertTrue(afterCommit.modifiedFiles().isEmpty());
        assertTrue(afterCommit.deletedFiles().isEmpty());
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

}
