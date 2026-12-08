package ch.supsi.minigit.backend.business.service;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.NothingToCommitException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BranchServiceCommitTest {

    // Verifica che il commit aggiorni il file modificato e lo stato del repository.
    @Test
    void commitsOneModifiedFileWithoutErrors() {
        RepositoryBusinessInterface model = mock(RepositoryBusinessInterface.class);
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        File file = new File("a.txt", "new content", branch);
        BranchService service = new BranchService(model);

        file.setCommittedContent("old content");
        branch.addFile(file);

        when(model.getCurrentRepository()).thenReturn(repository);

        service.commit("initial", List.of("a.txt"));

        assertEquals("initial", branch.getLastCommitMessage());
        assertEquals("new content", file.getCommittedContent());
        assertNotNull(file.getLastCommit());
        assertTrue(repository.hasUnsavedChanges());
    }

    // Verifica che un commit valido crei una versione con i dati richiesti.
    @Test
    void commitsOneModifiedFileAndCreatesVersion() {
        RepositoryBusinessInterface model = mock(RepositoryBusinessInterface.class);
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        File file = new File("a.txt", "new content", branch);
        BranchService service = new BranchService(model);

        file.setCommittedContent("old content");
        branch.addFile(file);

        when(model.getCurrentRepository()).thenReturn(repository);

        service.commit("initial", List.of("a.txt"));

        assertEquals(1, branch.getVersions().size());
        assertEquals(1, branch.getVersions().getFirst().getNumber());
        assertEquals("initial", branch.getVersions().getFirst().getMessage());
        assertEquals("new content",
                branch.getVersions().getFirst().getFiles().get("a.txt"));
    }

    // Verifica che due commit consecutivi producano versioni con snapshot distinti.
    @Test
    void createsImmutableHistoryForConsecutiveCommits() {
        RepositoryBusinessInterface model = mock(RepositoryBusinessInterface.class);
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        File file = new File("a.txt", "first content", branch);
        file.setCommittedContent(null);
        branch.addFile(file);
        when(model.getCurrentRepository()).thenReturn(repository);
        BranchService service = new BranchService(model);

        service.commit("first", List.of("a.txt"));
        file.setContentFile("second content");
        service.commit("second", List.of("a.txt"));

        assertEquals(2, branch.getVersions().size());
        assertEquals("first content",
                branch.getVersions().getFirst().getFiles().get("a.txt"));
        assertEquals("second content",
                branch.getVersions().get(1).getFiles().get("a.txt"));
    }

    // Verifica che il commit venga rifiutato quando il file indicato non esiste.
    @Test
    void rejectsCommitWithOneMissingFile() {
        RepositoryBusinessInterface model = mock(RepositoryBusinessInterface.class);
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        File file = new File("a.txt", "new content", branch);
        BranchService service = new BranchService(model);

        file.setCommittedContent("old content");
        branch.addFile(file);

        when(model.getCurrentRepository()).thenReturn(repository);

        assertThrows(FileNotFoundException.class,
                () -> service.commit("x", List.of("missing.txt")));

        assertNull(file.getLastCommit());
        assertNull(branch.getLastCommitMessage());
        assertFalse(repository.hasUnsavedChanges());
    }

    // Verifica che la presenza di un file inesistente annulli il commit intero.
    @Test
    void rejectsCommitWithOneExistingAndOneMissingFile() {
        RepositoryBusinessInterface model = mock(RepositoryBusinessInterface.class);
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        File file = new File("a.txt", "new content", branch);
        BranchService service = new BranchService(model);

        file.setCommittedContent("old content");
        branch.addFile(file);
        when(model.getCurrentRepository()).thenReturn(repository);

        assertThrows(FileNotFoundException.class,
                () -> service.commit("x", List.of("a.txt", "missing.txt")));

        assertNull(file.getLastCommit());
        assertNull(branch.getLastCommitMessage());
        assertFalse(repository.hasUnsavedChanges());
    }

    // Verifica che il commit venga rifiutato quando l'unico file non ha modifiche.
    @Test
    void rejectsCommitWithOneUnchangedFile() {
        RepositoryBusinessInterface model = mock(RepositoryBusinessInterface.class);
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        File file = new File("a.txt", "content", branch);
        BranchService service = new BranchService(model);

        file.setCommittedContent("content");
        branch.addFile(file);
        when(model.getCurrentRepository()).thenReturn(repository);

        assertThrows(NothingToCommitException.class,
                () -> service.commit("x", List.of("a.txt")));

        assertNull(file.getLastCommit());
        assertNull(branch.getLastCommitMessage());
        assertFalse(repository.hasUnsavedChanges());
    }

    // Verifica che un file senza modifiche annulli il commit anche se un altro e modificato.
    @Test
    void rejectsCommitWithOneModifiedAndOneUnchangedFile() {
        RepositoryBusinessInterface model = mock(RepositoryBusinessInterface.class);
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        File modified = new File("modified.txt", "new content", branch);
        File unchanged = new File("unchanged.txt", "content", branch);
        BranchService service = new BranchService(model);

        modified.setCommittedContent("old content");
        unchanged.setCommittedContent("content");
        branch.addFile(modified);
        branch.addFile(unchanged);

        when(model.getCurrentRepository()).thenReturn(repository);

        assertThrows(NothingToCommitException.class,
                () -> service.commit("x", List.of("modified.txt", "unchanged.txt")));

        assertNull(modified.getLastCommit());
        assertNull(unchanged.getLastCommit());
        assertNull(branch.getLastCommitMessage());
        assertFalse(repository.hasUnsavedChanges());
    }

    // Verifica che un commit senza file venga rifiutato senza creare versioni.
    @Test
    void rejectsCommitWithoutFiles() {
        RepositoryBusinessInterface model = mock(RepositoryBusinessInterface.class);
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        File file = new File("a.txt", "new content", branch);
        BranchService service = new BranchService(model);

        // anche con modifiche pendenti, un commit senza file non committa nulla
        branch.addFile(file);
        when(model.getCurrentRepository()).thenReturn(repository);

        assertThrows(NothingToCommitException.class, () -> service.commit("x", List.of()));
        assertThrows(NothingToCommitException.class, () -> service.commit("x", null));

        assertTrue(branch.getVersions().isEmpty());
        assertNull(file.getCommittedContent());
        assertNull(branch.getLastCommitMessage());
        assertFalse(repository.hasUnsavedChanges());
    }
}
