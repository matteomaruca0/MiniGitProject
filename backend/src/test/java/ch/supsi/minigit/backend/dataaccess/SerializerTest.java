package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.entity.Version;
import ch.supsi.minigit.backend.serializer.Serializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;


public class SerializerTest {

    private Repository repository;

    @BeforeEach
    public void setUp() {
        repository = new Repository("demo");
        Branch main = repository.getCurrentBranch();

        File file = new File("a.txt", "hello", main);
        file.setLastModified(LocalDateTime.of(2026, 1, 1, 10, 0));
        main.addFile(file);
        main.commit("first", List.of("a.txt"));

        Branch feature = main.deepCopy("feature");
        repository.addBranch(feature);
    }

    private Repository roundTrip(Repository toSerialize) {
        // serializza e deserializza un oggetto
        return Serializer.deserialize(Serializer.serialize(toSerialize), Repository.class);
    }

    @Test
    public void roundTripKeepsTheData() {
        //dopo serializzazione e deserializzazione restano tutti i dati
        Repository copy = roundTrip(repository);

        assertEquals("demo", copy.getNameRepo());
        assertEquals("main", copy.getCurrentBranchName());
        assertEquals(2, copy.getBranches().size());

        Branch main = copy.findBranchByName("main").orElseThrow();
        assertEquals("first", main.getLastCommitMessage());

        File file = main.getFiles().get(0);
        assertEquals("a.txt", file.getNameFile());
        assertEquals("hello", file.getContentFile());
        assertEquals("hello", file.getCommittedContent());
        assertEquals(LocalDateTime.of(2026, 1, 1, 10, 0), file.getLastModified());
        assertNotNull(file.getLastCommit());

        Version version = main.getVersions().get(0);
        assertEquals(1, version.getNumber());
        assertEquals("first", version.getMessage());
        assertEquals(Map.of("a.txt", "hello"), version.getFiles());
    }


    @Test
    public void roundTripRestoresTheBackReferences() {
        // Deve ricostruire i riferimenti al padre con lo stesso oggetto
        Repository copy = roundTrip(repository);

        for (Branch branch : copy.getBranches()) {
            assertSame(copy, branch.getRepository());
            for (File file : branch.getFiles()) {
                assertSame(branch, file.getBranch());
            }
            for (Version version : branch.getVersions()) {
                assertSame(branch, version.getBranch());
            }
        }
    }

}
