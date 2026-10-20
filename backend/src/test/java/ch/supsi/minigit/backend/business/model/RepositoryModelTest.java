package ch.supsi.minigit.backend.business.model;


import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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

        rpmodel.newRepository("minigit");

        assertNotNull(rpmodel.getCurrentRepository());
        assertEquals("minigit", rpmodel.getCurrentRepository().getNameRepo());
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

        rpmodel.newRepository("minigit");

        assertEquals(Optional.of("minigit"), rpmodel.getCurrentRepositoryName());
        assertEquals(Optional.of("main"), rpmodel.getCurrentBranchName());
    }
}
