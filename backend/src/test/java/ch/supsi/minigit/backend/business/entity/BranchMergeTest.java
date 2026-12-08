package ch.supsi.minigit.backend.business.entity;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

class BranchMergeTest {

    // Il merge sostituisce i file del branch corrente con copie di quelli del branch sorgente
    @Test
    void mergeFromReplacesTheFilesWithCopiesOfTheSourceOnes() {
        Repository repository = new Repository("repo");
        Branch target = repository.getCurrentBranch();
        target.addFile(new File("old.txt", "old", target));

        Branch source = new Branch("dev", repository);
        File sourceFile = new File("a.txt", "content", source);
        source.addFile(sourceFile);
        source.setLastCommitMessage("dev commit");

        target.mergeFrom(source);

        assertEquals(1, target.getFiles().size());
        File merged = target.getFiles().getFirst();
        assertEquals("a.txt", merged.getNameFile());
        assertEquals("content", merged.getContentFile());
        assertNotSame(sourceFile, merged);
        assertSame(target, merged.getBranch());
        assertEquals("dev commit", target.getLastCommitMessage());
        // il branch sorgente resta invariato
        assertEquals(List.of("a.txt"), source.getFiles().stream().map(File::getNameFile).toList());
        assertSame(sourceFile, source.getFiles().getFirst());
    }

    // Il merge di un branch in se stesso non modifica i file
    @Test
    void mergeFromItselfKeepsTheFiles() {
        Repository repository = new Repository("repo");
        Branch branch = repository.getCurrentBranch();
        File file = new File("a.txt", "content", branch);
        branch.addFile(file);

        branch.mergeFrom(branch);

        assertEquals(1, branch.getFiles().size());
        assertSame(file, branch.getFiles().getFirst());
    }
}
