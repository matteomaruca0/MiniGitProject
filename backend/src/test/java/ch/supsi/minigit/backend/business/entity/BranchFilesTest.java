package ch.supsi.minigit.backend.business.entity;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BranchFilesTest {

    // Verifica che le liste restituite dai getter non permettano di modificare il branch
    @Test
    void theListsOfTheGettersAreReadOnly() {
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        File file = new File("a.txt", "content", branch);

        assertThrows(UnsupportedOperationException.class, () -> branch.getFiles().add(file));
        assertThrows(UnsupportedOperationException.class, () -> branch.getDeletedFiles().add("a.txt"));
        assertThrows(UnsupportedOperationException.class, () -> branch.getVersions().clear());
        assertThrows(UnsupportedOperationException.class, () -> repository.getBranches().clear());
        assertTrue(branch.getFiles().isEmpty());
        assertEquals(1, repository.getBranches().size());
    }

    // Verifica che i getter mostrino lo stato attuale del branch
    @Test
    void theListsOfTheGettersFollowTheChangesOfTheBranch() {
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        List<File> files = branch.getFiles();

        branch.addFile(new File("a.txt", "", branch));

        assertEquals(1, files.size());
    }

    // Verifica che ricreare un file cancellato lo tolga dai file cancellati.
    @Test
    void aDeletedFileAddedAgainIsNoLongerDeleted() {
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        File file = new File("a.txt", "content", branch);
        branch.addFile(file);
        branch.commit("add file", List.of("a.txt"));
        branch.removeFile(file);

        branch.addFile(new File("a.txt", "", branch));

        assertTrue(branch.getDeletedFiles().isEmpty());
        assertEquals(1, branch.getFiles().size());
    }
}
