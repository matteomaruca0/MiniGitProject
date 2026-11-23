package ch.supsi.minigit.backend.business.entity;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class BranchVersionTest {

    // Verifica che commit consecutivi producano snapshot separati.
    @Test
    void consecutiveCommitsCreateSeparateSnapshots() {
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        File file = new File("a.txt", "first", branch);

        branch.addFile(file);
        branch.commit("first commit", List.of("a.txt"));
        file.setContentFile("second");
        branch.commit("second commit", List.of("a.txt"));

        assertEquals(2, branch.getVersions().size());
        assertEquals(1, branch.getVersions().getFirst().getNumber());
        assertEquals(2, branch.getVersions().get(1).getNumber());
        assertEquals("first", branch.getVersions().getFirst().getFiles().get("a.txt"));
        assertEquals("second", branch.getVersions().get(1).getFiles().get("a.txt"));
    }

    // Verifica che un file cancellato sia escluso dalla versione successiva.
    @Test
    void deletedFileIsAbsentFromNextSnapshot() {
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        File file = new File("a.txt", "content", branch);

        branch.addFile(file);
        branch.commit("add file", List.of("a.txt"));
        branch.getFiles().remove(file);
        branch.getDeletedFiles().add("a.txt");
        branch.commit("delete file", List.of("a.txt"));

        assertEquals(Map.of(), branch.getVersions().get(1).getFiles());
    }
}
