package ch.supsi.minigit.backend.business.model;


import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

public class RepositoryModelTest {

    @BeforeEach
    void resetRepository() {
        RepositoryModel.getInstance().setCurrentRepository(null);
    }

    // the data access is mocked: nothing is saved
    private static RepositoryModel newRepositoryModel() {
        //return new RepositoryModel(mock(RepositoryDataAccessInterface.class));
        return RepositoryModel.getInstance();
    }

    //Has to create a new Repo with the initial main branch
    @Test
    public void newRepoTest(){
        RepositoryModel rpmodel = newRepositoryModel();

        rpmodel.newRepository();

        assertNotNull(rpmodel.getCurrentRepository());
        assertNull(rpmodel.getCurrentRepository().getNameRepo());
        assertEquals("main", rpmodel.getCurrentRepository().getBranches().getFirst().getNameBranch());
    }

    // Q&A 7: the clients start without a repository
    @Test
    public void withoutAnOpenRepositoryThereIsNoRepositoryNorBranchName(){
        RepositoryModel rpmodel = newRepositoryModel();

        assertEquals(Optional.empty(), rpmodel.getCurrentRepositoryName());
        assertEquals(Optional.empty(), rpmodel.getCurrentBranchName());
    }

    @Test
    public void aNewRepositoryIsOnTheMainBranch(){
        RepositoryModel rpmodel = newRepositoryModel();

        rpmodel.newRepository();

        assertEquals(Optional.empty(), rpmodel.getCurrentRepositoryName());
        assertEquals(Optional.of("main"), rpmodel.getCurrentBranchName());
    }

    // user story 4: quitting asks the user only if some work would be lost
    @Test
    public void withoutAnOpenRepositoryThereAreNoUnsavedChanges(){
        assertFalse(newRepositoryModel().hasUnsavedChanges());
    }

    @Test
    public void aNewRepositoryHasUnsavedChanges(){
        RepositoryModel rpmodel = newRepositoryModel();

        rpmodel.newRepository();

        // user story 1: a new repository is not saved
        assertTrue(rpmodel.hasUnsavedChanges());
    }

    @Test
    public void theUnsavedChangesAreTheOnesOfTheOpenRepository(){
        RepositoryModel rpmodel = newRepositoryModel();
        Repository repository = new Repository("myrepo");
        rpmodel.setCurrentRepository(repository);

        assertFalse(rpmodel.hasUnsavedChanges());

        repository.markUnsavedChanges();
        assertTrue(rpmodel.hasUnsavedChanges());
    }

    // Q&A 7: without a repository the file manager is empty
    @Test
    public void withoutAnOpenRepositoryThereAreNoFiles(){
        assertEquals(List.of(), newRepositoryModel().getCurrentBranchFileNames());
    }

    @Test
    public void aNewRepositoryHasNoFiles(){
        RepositoryModel rpmodel = newRepositoryModel();

        rpmodel.newRepository();

        assertEquals(List.of(), rpmodel.getCurrentBranchFileNames());
    }

    @Test
    public void theFilesAreTheOnesOfTheCurrentBranchInAlphabeticalOrder(){
        RepositoryModel rpmodel = newRepositoryModel();
        Repository repository = new Repository("myrepo");
        Branch main = repository.getCurrentBranch();
        main.addFile(new File("b.txt", "", main));
        main.addFile(new File("a.txt", "", main));

        Branch dev = new Branch("dev", repository);
        dev.addFile(new File("c.txt", "", dev));
        repository.addBranch(dev);

        rpmodel.setCurrentRepository(repository);
        assertEquals(List.of("a.txt", "b.txt"), rpmodel.getCurrentBranchFileNames());

        repository.setCurrentBranch(dev);
        assertEquals(List.of("c.txt"), rpmodel.getCurrentBranchFileNames());
    }
}

/*
package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Branch;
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

    private PreferencesDataAccessInterface preferencesDataAccess = PreferencesPropertiesDataAccess.getInstance();
    private RepositoryBusinessInterface repositoryBusiness = RepositoryModel.getInstance();

    //saveAs
    @Test
    public void saveAsTest(){
        Path repositoryPath = tmpDir.resolve("repo.json");

        //new Repo
        repositoryBusiness.newRepository();

        //save as
        assertTrue(repositoryBusiness.saveRepositoryAs(repositoryPath.toString(), ""));

        //verify the repo's name
        assertEquals("repo", repositoryBusiness.getCurrentRepositoryName().orElse(null));
    }

    //save
    @Test
    public void saveTest(){
        Path repositoryPath = tmpDir.resolve("repo.json");

        //new repo
        repositoryBusiness.newRepository();

        //save as
        assertTrue(repositoryBusiness.saveRepositoryAs(repositoryPath.toString(), ""));

        //modify
        repositoryBusiness.getCurrentRepository().addBranch(new Branch("sprint/01", repositoryBusiness.getCurrentRepository()));

        //save
        assertTrue(repositoryBusiness.saveRepository(""));
    }

    //load
    @Test
    public void loadTest(){
        Path repositoryPath = tmpDir.resolve("repo.json");

        //new repo
        repositoryBusiness.newRepository();

        //save as
        assertTrue(repositoryBusiness.saveRepositoryAs(repositoryPath.toString(), ""));

        //modify
        repositoryBusiness.getCurrentRepository().addBranch(new Branch("sprint/01", repositoryBusiness.getCurrentRepository()));

        //save
        assertTrue(repositoryBusiness.saveRepository(""));

        //quit the old repo
        this.repositoryBusiness.newRepository();

        //load
        assertTrue(repositoryBusiness.loadRepository(repositoryPath.toString()));
        assertEquals("repo", repositoryBusiness.getCurrentRepositoryName().orElse(null));
        assertTrue(repositoryBusiness.getCurrentRepository().getBranches().contains(new Branch("sprint/01", repositoryBusiness.getCurrentRepository())));
    }

}

 */
