package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.interfaces.PreferencesDataAccessInterface;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.backend.dataaccess.properties.PreferencesPropertiesDataAccess;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class RepositoryFsDataAccessTest {

    @TempDir
    Path tmpDir;

    private RepositoryFsDataAccess repositoryFsDataAccess = RepositoryFsDataAccess.getInstance();

    //saveAs
    @Test
    public void saveAsTest() throws Exception {
        Path repositoryPath = tmpDir.resolve("repo.json");

        //new Repo
        Repository repository = new Repository(null);

        //save as
        assertNotNull(repositoryFsDataAccess.saveAs(repository, repositoryPath.toString()));

        //verify the repo's name
        assertEquals("repo", repository.getNameRepo());
    }

    //save
    @Test
    public void saveTest() throws Exception{
        Path repositoryPath = tmpDir.resolve("repo.json");

        //new repo
        Repository repository = new Repository(null);

        //save as
        assertNotNull(repositoryFsDataAccess.saveAs(repository, repositoryPath.toString()));

        //modify
        repository.addBranch(new Branch("sprint/01", repository));

        //save
        assertNotNull(repositoryFsDataAccess.save(repository));
    }

    //load
    @Test
    public void loadTest() throws Exception{
        Path repositoryPath = tmpDir.resolve("repo.json");

        //new repo
        Repository repository = new Repository(null);

        //save as
        assertNotNull(repositoryFsDataAccess.saveAs(repository, repositoryPath.toString()));

        //modify
        repository.addBranch(new Branch("sprint/01", repository));

        //save
        assertNotNull(repositoryFsDataAccess.save(repository));

        //load
        Repository loaded = repositoryFsDataAccess.load(repositoryPath.toString());

        assertNotNull(loaded);
        assertEquals("repo", loaded.getNameRepo());
        assertTrue(loaded.getBranches().contains(new Branch("sprint/01", loaded)));
    }

}
