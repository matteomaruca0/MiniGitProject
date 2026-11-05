package ch.supsi.minigit.backend.business.service;

import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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
        repository.getCurrentBranch().commit("Initial commit");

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
        repository.getCurrentBranch().commit("Initial commit");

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
        repository.getCurrentBranch().commit("Commit 1");

        // Modify a.txt, delete b.txt, add c.txt
        fileService.saveFileContent(new SaveFileRequest("a.txt", "modified content"));
        fileService.removeFiles("b.txt");
        fileService.addFiles("c.txt");

        BranchStatusDTO beforeCommit = branchService.branchStatus();
        assertEquals(List.of("c.txt"), beforeCommit.addedFiles());
        assertEquals(List.of("a.txt"), beforeCommit.modifiedFiles());
        assertEquals(List.of("b.txt"), beforeCommit.deletedFiles());

        // Commit all changes
        repository.getCurrentBranch().commit("Commit all changes");

        // Acceptance criteria: Status is empty right after a commit of all changes
        BranchStatusDTO afterCommit = branchService.branchStatus();
        assertTrue(afterCommit.addedFiles().isEmpty());
        assertTrue(afterCommit.modifiedFiles().isEmpty());
        assertTrue(afterCommit.deletedFiles().isEmpty());
    }
}

